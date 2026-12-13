package com.gmail.aydinov.sergey.simple_debugger_plugin.core.data_provider;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.ValueCategory;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.InspectionHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.DataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.TerminableDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.TripletDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.BreadCrumbDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.MapEntryDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection.MapPageDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes.SimpleDebuggerEventType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.DebugEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.SimpleDebuggerEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.debug_event.DebugEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.utils.DebugUtils;
import com.sun.jdi.BooleanValue;
import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.ClassType;
import com.sun.jdi.Field;
import com.sun.jdi.IncompatibleThreadStateException;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.InvocationException;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.Value;

/**
 * Provides paginated access to the entries of a {@link java.util.Map} object in
 * the target application.
 * <p>
 * Map entries are retrieved through JDI by iterating over the map's key set and
 * obtaining the corresponding values. Retrieved entries are stored as they are
 * loaded, allowing subsequent page requests to reuse them.
 * </p>
 * <p>
 * Loading is performed asynchronously, and the current page request can be
 * terminated without discarding entries already retrieved.
 * </p>
 *
 * @author Sergei Aidinov
 * @author <a href="https://am.linkedin.com/in/sergei-aidinov">LinkedIn</a>
 * @see <a href="mailto:sergey.aydinov@gmail.com">sergey.aydinov@gmail.com</a>
 * @since 2.0
 */
public final class MapDataProvider implements TerminableDataProvider {
	private final UniversalElementRepresentation mapRepresentation;
	private final InspectionHandlerContext inspectionHandlerContext;
	private final NavigableMap<Integer, Map.Entry<Value, Value>> mapElements = new ConcurrentSkipListMap<>();
	private final DebugEventCollector debugEventCollector = SimpleDebuggerEventCollector.instance();
	private final AtomicInteger order = new AtomicInteger(0);
	private ThreadReference thread = null;
	private ObjectReference iterator;
	private Method hasNextMethod = null;
	private Method nextMethod = null;
	private Method getMethod = null;
	private ClassType iteratorType = null;
	private Integer pageNumber = null;
	private volatile String totalPages = "calculating...";
	private volatile String totalEntries = "calculating...";
	private InitializationState initState = InitializationState.NOT_STARTED;
	private final AtomicBoolean allElementsLoaded = new AtomicBoolean(false);
	private final AtomicBoolean readingInProgress = new AtomicBoolean(false);
	private final AtomicBoolean currentRequestActive = new AtomicBoolean(true);
	private long dataProviderHolderId;

	public MapDataProvider(long id, UniversalElementRepresentation mapRepresentation,
			InspectionHandlerContext inspectionHandlerContext) {
		dataProviderHolderId = id;
		this.mapRepresentation = mapRepresentation;
		this.inspectionHandlerContext = inspectionHandlerContext;
	}

	private enum InitializationState {
		NOT_STARTED, IN_PROGRESS, SUCCESS, FAILED
	}

	/**
	 * Handles a request for a page of map entries.
	 * <p>
	 * If the requested page has not yet been loaded, entry retrieval is started or
	 * resumed as necessary.
	 * </p>
	 *
	 * @param pageNumber the zero-based page number; {@code null} requests the first
	 *                   page
	 */
	@Override
	public void handlePageRequest(Integer pageNumber) {
		if (Objects.isNull(pageNumber))
			this.pageNumber = 0;
		else
			this.pageNumber = pageNumber;
		currentRequestActive.set(true);
		DataProvider.jdiAccessLock.lock();
		try {
			if (initState == InitializationState.NOT_STARTED) {
				initState = InitializationState.IN_PROGRESS;
				if (initiate())
					initState = InitializationState.SUCCESS;
				else
					initState = InitializationState.FAILED;
			}
		} finally {
			DataProvider.jdiAccessLock.unlock();
		}
		DataProvider.jdiAccessLock.lock();
		try {
			if (readingInProgress.compareAndSet(false, true))
				iterateThroughMap();
		} finally {
			DataProvider.jdiAccessLock.unlock();
		}
		NavigableMap<Integer, Entry<Value, Value>> selectedItems = waitForPageLoading();
		if (!currentRequestActive.get())
			return;
		MapPageDTO<InnerElementRepresentationDTO, InnerElementRepresentationDTO> page = createPageOfMap(
				mapRepresentation, selectedItems);
		List<PairDTO<Integer, BreadCrumbDTO>> breadCrumbs = inspectionHandlerContext.getInspectionSeanceCache()
				.groupBreadCrumbsintoPairs();
		page.setBreadcrumbs(breadCrumbs);
		debugEventCollector.collectDebugEvent(new DebugEvent<>(
				SimpleDebuggerEventTypes.SimpleDebuggerEventType.DISPLAY_PAGE_OF_INSPECTABLE_MAP, page));
		debugEventCollector.collectDebugEvent(
				new DebugEvent<>(SimpleDebuggerEventTypes.SimpleDebuggerEventType.CLOSE_LOADING_POPUP, null));
	}

	/**
	 * Iterates over the key set of the target map and retrieves the corresponding
	 * values through JDI.
	 * <p>
	 * Each key-value pair is stored in {@code mapElements} using a zero-based
	 * index. Object references encountered as keys or values are registered in the
	 * Inspection Seance cache.
	 * </p>
	 * <p>
	 * Iteration runs in a background thread while the current page request is
	 * active. When all map entries have been retrieved, the provider updates the
	 * total number of entries and pages.
	 * </p>
	 */
	private void iterateThroughMap() {
		if (allElementsLoaded.get())
			return;
		new Thread(() -> {
			try {
				while (currentRequestActive.get()) {
					DataProvider.jdiAccessLock.lock();
					try {
						final Value hasNextVal = iterator.invokeMethod(thread, hasNextMethod, Collections.emptyList(),
								ObjectReference.INVOKE_SINGLE_THREADED);
						if (!(hasNextVal instanceof BooleanValue bv))
							break;
						if (!bv.value()) {
							allElementsLoaded.set(true);
							break;
						}
						final Value key = iterator.invokeMethod(thread, nextMethod, Collections.emptyList(),
								ObjectReference.INVOKE_SINGLE_THREADED);
						final Value value = mapRepresentation.getObjectReference().invokeMethod(thread, getMethod,
								Collections.singletonList(key), ObjectReference.INVOKE_SINGLE_THREADED);
						if (key instanceof ObjectReference keyObjectReference)
							inspectionHandlerContext.getInspectionSeanceCache().getLoadedPieces()
									.put(keyObjectReference.uniqueID(), keyObjectReference);
						if (value instanceof ObjectReference valueObjectReference)
							inspectionHandlerContext.getInspectionSeanceCache().getLoadedPieces()
									.put(valueObjectReference.uniqueID(), valueObjectReference);
						final int index = order.getAndIncrement();
						mapElements.put(index, new AbstractMap.SimpleEntry<>(key, value));
					} catch (Exception e) {
						break;
					} finally {
						DataProvider.jdiAccessLock.unlock();
					}
				}
				if (allElementsLoaded.get()) {
					totalEntries = String.valueOf(mapElements.size());
					final int total = Integer.parseInt(totalEntries);
					final int pages = (total + DebugUtils.PAGE_SIZE - 1) / DebugUtils.PAGE_SIZE;
					totalPages = String.valueOf(pages);
				}
			} finally {
				readingInProgress.set(false);
			}
		}).start();
	}

	/**
	 * Initializes the JDI references and methods required to iterate over the
	 * target map.
	 * <p>
	 * First, obtains the reference type of the target object and verifies that it
	 * is a {@link ClassType}. The method then checks whether the class implements
	 * {@link java.util.Map} by examining its directly implemented and inherited
	 * interfaces returned by {@link ClassType#allInterfaces()}.
	 * </p>
	 * <p>
	 * Next, resolves the concrete implementation of
	 * {@link java.util.Map#get(Object)} and stores it for retrieving values
	 * corresponding to map keys. It also obtains the thread associated with the
	 * breakpoint event, which is used for subsequent JDI method invocations.
	 * </p>
	 * <p>
	 * The method then resolves and invokes {@link java.util.Map#keySet()} on the
	 * target object to obtain its key set. From the returned object, it resolves
	 * and invokes {@link java.util.Set#iterator()} to obtain an iterator over the
	 * map keys.
	 * </p>
	 * <p>
	 * Finally, obtains the iterator's reference type and resolves its
	 * {@code hasNext()} and {@code next()} methods. These methods are stored for
	 * use during map traversal.
	 * </p>
	 * <p>
	 * All target application methods are invoked using
	 * {@link ObjectReference#INVOKE_SINGLE_THREADED}. If a required reference,
	 * method, or expected object type cannot be obtained, initialization fails and
	 * the method returns {@code false}.
	 * </p>
	 *
	 * @return {@code true} if all required JDI references and methods have been
	 *         successfully initialized; {@code false} otherwise
	 */
	private boolean initiate() {
		ReferenceType refType = mapRepresentation.getObjectReference().referenceType();
		if (!(refType instanceof ClassType classType))
			return false;
		boolean isMap = classType.allInterfaces().stream().anyMatch(iface -> "java.util.Map".equals(iface.name()));
		if (!isMap)
			return false;
		Method getMethod = classType.concreteMethodByName("get", "(Ljava/lang/Object;)Ljava/lang/Object;");
		if (getMethod == null)
			return false;
		this.getMethod = getMethod;
		thread = inspectionHandlerContext.getBreakpointEvent().thread();
		Method keySetMethod = classType.concreteMethodByName("keySet", "()Ljava/util/Set;");
		if (keySetMethod == null)
			return false;
		Value keySetValue = null;
		try {
			keySetValue = mapRepresentation.getObjectReference().invokeMethod(thread, keySetMethod,
					Collections.emptyList(), ObjectReference.INVOKE_SINGLE_THREADED);
		} catch (InvalidTypeException | ClassNotLoadedException | IncompatibleThreadStateException
				| InvocationException e) {
			e.printStackTrace();
		}
		if (!(keySetValue instanceof ObjectReference keySetRef))
			return false;
		ReferenceType keySetType = keySetRef.referenceType();
		if (!(keySetType instanceof ClassType keySetClass))
			return false;
		Method iteratorMethod = keySetClass.concreteMethodByName("iterator", "()Ljava/util/Iterator;");
		if (iteratorMethod == null)
			return false;
		Value iteratorValue = null;
		try {
			iteratorValue = keySetRef.invokeMethod(thread, iteratorMethod, Collections.emptyList(),
					ObjectReference.INVOKE_SINGLE_THREADED);
		} catch (InvalidTypeException | ClassNotLoadedException | IncompatibleThreadStateException
				| InvocationException e) {
			e.printStackTrace();
		}
		if (!(iteratorValue instanceof ObjectReference iterator))
			return false;
		this.iterator = iterator;
		iteratorType = (ClassType) this.iterator.referenceType();
		hasNextMethod = iteratorType.concreteMethodByName("hasNext", "()Z");
		nextMethod = iteratorType.concreteMethodByName("next", "()Ljava/lang/Object;");
		if (hasNextMethod == null || nextMethod == null)
			return false;
		return true;
	}

	/**
	 * Creates a page DTO representing the requested portion of a map.
	 * <p>
	 * Converts the retrieved key-value pairs into map entry DTOs. For object
	 * references used as keys or values, their subordinate elements are also
	 * retrieved and included in the corresponding entry representations.
	 * </p>
	 * <p>
	 * The resulting page contains the map representation, page metadata, and the
	 * converted map entries.
	 * </p>
	 *
	 * @param mapRepresentation the representation of the map being inspected
	 * @param selectedItems     the retrieved map entries indexed by their iteration
	 *                          order
	 * @return the DTO representing the requested map page
	 */
	private MapPageDTO<InnerElementRepresentationDTO, InnerElementRepresentationDTO> createPageOfMap(
			UniversalElementRepresentation mapRepresentation,
			NavigableMap<Integer, Entry<Value, Value>> selectedItems) {
		List<Integer> sortedIndexes = selectedItems.keySet().stream().sorted().toList();
		Map<MapEntryDTO, MapEntryDTO> collectionElements = new LinkedHashMap<>();
		for (Integer order : sortedIndexes) {
			Value keyValue = selectedItems.get(order).getKey();
			Value valueValue = selectedItems.get(order).getValue();
			if ((keyValue == null || keyValue instanceof ObjectReference)
					&& (valueValue == null || valueValue instanceof ObjectReference)) {
				ObjectReference keyReference = (ObjectReference) keyValue;
				ObjectReference valueReference = (ObjectReference) valueValue;
				List<UniversalElementRepresentation> keySubordinates = keyReference == null ? Collections.emptyList()
						: populateSubordinatesElements(keyReference);
				List<UniversalElementRepresentation> valueSubordinates = valueReference == null
						? Collections.emptyList()
						: populateSubordinatesElements(valueReference);
				List<InnerElementRepresentationDTO> keyEntries = keySubordinates.stream()
						.map(e -> InnerElementRepresentationDTO.InnerElementRepresentationDTOFactory.fromElement(e))
						.toList();
				List<InnerElementRepresentationDTO> valueEntries = valueSubordinates.stream()
						.map(e -> InnerElementRepresentationDTO.InnerElementRepresentationDTOFactory.fromElement(e))
						.toList();
				String keyValueText = keyReference == null ? "<null>"
						: DebugUtils.getObjectReferenceValueAsString(keyReference) + " (" + keyReference.type().name()
								+ ", id=" + keyReference.uniqueID() + ")";
				ValueCategory keyCategory = DebugUtils.determineValueCategory(keyValue);
				ValueCategory valueCategory = DebugUtils.determineValueCategory(valueValue);
				String valueValueText = valueReference == null ? "<null>"
						: DebugUtils.getObjectReferenceValueAsString(valueReference) + " (id="
								+ valueReference.uniqueID() + ")";
				collectionElements.put(
						new MapEntryDTO(null, keyValueText, keyReference == null ? -1L : keyReference.uniqueID(),
								keyCategory, keyEntries, keyReference == null ? null : keyReference.type().name()),
						new MapEntryDTO(
								keyReference == null ? "<null>"
										: DebugUtils.getObjectReferenceValueAsString(keyReference),
								valueValueText, valueReference == null ? -1L : valueReference.uniqueID(), valueCategory,
								valueEntries, valueReference == null ? null : valueReference.type().name()));
			}
		}
		int fromIndex = pageNumber * DebugUtils.PAGE_SIZE;
		final int mapSize = mapElements.size();
		int toIndex = (mapSize >= fromIndex + DebugUtils.PAGE_SIZE) ? (fromIndex + DebugUtils.PAGE_SIZE - 1)
				: mapSize - 1;
		InnerElementRepresentationDTO mapRepresentationDto = InnerElementRepresentationDTO.InnerElementRepresentationDTOFactory
				.fromElement(mapRepresentation);
		MapPageDTO<InnerElementRepresentationDTO, InnerElementRepresentationDTO> page = MapPageDTO
				.<InnerElementRepresentationDTO, InnerElementRepresentationDTO>builder().anchorMap(mapRepresentationDto)
				.objectId(mapRepresentation.getObjectReferenceId()).elementName(mapRepresentation.getElementName())
				.elementType(mapRepresentation.getAdditionalInfo()).totalEntries(totalEntries).currentPage(pageNumber)
				.totalPages(totalPages).fromIndex(fromIndex).toIndex(toIndex).entries(collectionElements)
				.anchorTag(mapRepresentation.getTag()).build();
		return page;
	}

	/**
	 * Waits for the requested page of map entries to become available.
	 * <p>
	 * If {@code pageNumber} is {@code null}, initializes it to {@code 0}. The
	 * method then repeatedly retrieves the entries belonging to the requested page
	 * from {@code mapElements}. The page range is determined using
	 * {@link DebugUtils#PAGE_SIZE} and includes the starting index but excludes the
	 * ending index.
	 * </p>
	 * <p>
	 * The method returns the retrieved entries as soon as either:
	 * </p>
	 * <ul>
	 * <li>the requested page contains {@link DebugUtils#PAGE_SIZE} entries;</li>
	 * <li>the entire map has been traversed, in which case the page may contain
	 * fewer entries than the configured page size.</li>
	 * </ul>
	 * <p>
	 * While waiting for the requested page, the method checks the available entries
	 * every 250 milliseconds. If loading progresses through one or more
	 * intermediate pages preceding the requested page, a
	 * {@link SimpleDebuggerEventType#SHOW_LOADING_POPUP} event is published to
	 * report the page currently being loaded. Each intermediate page notification
	 * is sent at most once during a single invocation.
	 * </p>
	 * <p>
	 * Waiting continues while the current page request is active. If the thread is
	 * interrupted during the waiting period, its interrupted status is restored and
	 * the method stops waiting.
	 * </p>
	 * <p>
	 * If the current page request becomes inactive, the method returns the entries
	 * retrieved for the requested page so far.
	 * </p>
	 *
	 * @return a navigable map containing the entries currently available for the
	 *         requested page; may contain fewer than {@link DebugUtils#PAGE_SIZE}
	 *         entries if loading is complete, interrupted, or the current request
	 *         is no longer active
	 */
	private NavigableMap<Integer, Entry<Value, Value>> waitForPageLoading() {
		if (Objects.isNull(pageNumber))
			pageNumber = 0;
		NavigableMap<Integer, Entry<Value, Value>> selectedItems = Collections.emptyNavigableMap();
		int lastSentPageNumber = -1;
		while (currentRequestActive.get()) {
			selectedItems = mapElements.subMap(pageNumber * DebugUtils.PAGE_SIZE, true,
					pageNumber * DebugUtils.PAGE_SIZE + DebugUtils.PAGE_SIZE, false);
			if (selectedItems.size() == DebugUtils.PAGE_SIZE)
				return selectedItems;
			if (allElementsLoaded.get())
				return selectedItems;
			try {
				Thread.sleep(250);
			} catch (InterruptedException ignored) {
				Thread.currentThread().interrupt();
				break;
			}
			if (((mapElements.size() / DebugUtils.PAGE_SIZE) > lastSentPageNumber)
					&& ((mapElements.size() / DebugUtils.PAGE_SIZE) < pageNumber)) {
				debugEventCollector.collectDebugEvent(new DebugEvent<>(SimpleDebuggerEventType.SHOW_LOADING_POPUP,
						TripletDTO.of("Loading page: " + (mapElements.size() / DebugUtils.PAGE_SIZE),
								mapElements.size() / DebugUtils.PAGE_SIZE, dataProviderHolderId)));
				lastSentPageNumber = mapElements.size() / DebugUtils.PAGE_SIZE;
			}
		}
		return selectedItems;
	}

	/**
	 * Creates subordinate element representations for the methods and fields of the
	 * specified target object.
	 * <p>
	 * If {@code objRef} is {@code null}, returns an empty list. Otherwise, obtains
	 * the object's reference type and inspects all methods and fields available
	 * through JDI, including inherited members.
	 * </p>
	 * <p>
	 * For each method that is not excluded by
	 * {@link DebugUtils#shouldSkipMethod(Method)}, creates a
	 * {@link UniversalElementRepresentation} containing:
	 * </p>
	 * <ul>
	 * <li>the method name and return type;</li>
	 * <li>the method's argument type names;</li>
	 * <li>its fully qualified textual signature;</li>
	 * <li>its static modifier;</li>
	 * <li>the {@code METHOD} element type and {@code INNER} role.</li>
	 * </ul>
	 * <p>
	 * For each field, retrieves its current value through
	 * {@link #getFieldValue(Field, ObjectReference)} and creates a
	 * {@link UniversalElementRepresentation} containing:
	 * </p>
	 * <ul>
	 * <li>the field name and declared type;</li>
	 * <li>its current value converted to a textual representation;</li>
	 * <li>its static modifier;</li>
	 * <li>the value category determined from the retrieved value;</li>
	 * <li>the {@code FIELD} element type and {@code INNER} role.</li>
	 * </ul>
	 * <p>
	 * All generated representations reference the specified object and its
	 * reference type. Each representation receives a newly generated unique
	 * identifier, has no parent identifier, and is assigned level {@code -1}.
	 * Method representations have an unspecified value category.
	 * </p>
	 * <p>
	 * Access to JDI is protected by {@link DataProvider#jdiAccessLock}, which is
	 * released after inspection, including when an exception occurs.
	 * </p>
	 *
	 * @param objRef the JDI reference to the target object whose methods and fields
	 *               are to be represented
	 * @return a list of subordinate representations of the object's methods and
	 *         fields, or an empty list if {@code objRef} is {@code null}
	 */
	public List<UniversalElementRepresentation> populateSubordinatesElements(ObjectReference objRef) {
		if (objRef == null)
			return Collections.emptyList();
		List<UniversalElementRepresentation> subordinates = new ArrayList<>();
		DataProvider.jdiAccessLock.lock();
		try {
			ReferenceType refType = objRef.referenceType();
			for (Method method : refType.allMethods()) {
				if (DebugUtils.shouldSkipMethod(method))
					continue;
				List<String> args = method.argumentTypeNames();
				String methodArgs = String.join(", ", args);
				subordinates.add(UniversalElementRepresentation.builder().referenceType(refType).objectReference(objRef)
						.elementName(method.name() + "()").additionalInfo(method.returnTypeName())
						.elementType(UniversalElementRepresentation.UniversalElementType.METHOD)
						.currentRole(UniversalElementRepresentation.CurrentRole.INNER)
						.value(refType.name() + "." + method.name() + "(" + methodArgs + ")")
						.isStatic(method.isStatic())
						.valueCategory(UniversalElementRepresentation.ValueCategory.NOT_SPECIFIED)
						.typeOrReturnType(method.returnTypeName()).uniqueId(UUID.randomUUID()).parentUniqueId(null)
						.level(-1).build());
			}
			for (Field field : refType.allFields()) {
				Value value = getFieldValue(field, objRef);
				String valueText = DebugUtils.getLocalVariableValueAsString(value);
				subordinates.add(UniversalElementRepresentation.builder().referenceType(refType).objectReference(objRef)
						.elementName(field.name()).additionalInfo(field.typeName())
						.elementType(UniversalElementRepresentation.UniversalElementType.FIELD)
						.currentRole(UniversalElementRepresentation.CurrentRole.INNER).value(valueText)
						.isStatic(field.isStatic()).valueCategory(DebugUtils.determineValueCategory(value))
						.typeOrReturnType(field.typeName()).uniqueId(UUID.randomUUID()).parentUniqueId(null).level(-1)
						.build());
			}
		} finally {
			DataProvider.jdiAccessLock.unlock();
		}
		return subordinates;
	}

	/**
	 * Retrieves the current value of the specified field from the target
	 * application.
	 * <p>
	 * For static fields, obtains the value from the field's declaring type using
	 * {@link ReferenceType#getValue(Field)}. For instance fields, retrieves the
	 * value from the specified object reference using
	 * {@link ObjectReference#getValue(Field)}, provided that {@code instance} is
	 * not {@code null}.
	 * </p>
	 * <p>
	 * If the field is an instance field and no object reference is supplied, or if
	 * an exception occurs while accessing the field, returns {@code null}.
	 * </p>
	 *
	 * @param field    the field whose value is to be retrieved
	 * @param instance the object reference from which to retrieve an instance field
	 *                 value; ignored for static fields
	 * @return the current field value, or {@code null} if it cannot be retrieved
	 */
	private Value getFieldValue(Field field, ObjectReference instance) {
		try {
			if (field.isStatic()) {
				return field.declaringType().getValue(field);
			}
			if (instance != null) {
				return instance.getValue(field);
			}
			return null;
		} catch (Exception e) {
			return null;
		}
	}

	/**
	 * Terminates the current page request by marking it as inactive.
	 * <p>
	 * This causes the background map iteration to stop when it next checks the
	 * request state. Entries already retrieved remain available for subsequent page
	 * requests.
	 * </p>
	 */
	@Override
	public void terminateCurrentRequest() {
		currentRequestActive.set(false);
	}

	@Override
	public long getDataProviderHolderId() {
		return dataProviderHolderId;
	}
}