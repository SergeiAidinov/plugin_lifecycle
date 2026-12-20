package com.gmail.aydinov.sergey.simple_debugger_plugin.core.data_provider;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NavigableMap;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.InspectionHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.DataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.TerminableDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.TripletDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.BreadCrumbDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection.ArrayPageDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes.SimpleDebuggerEventType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.DebugEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.SimpleDebuggerEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.debug_event.DebugEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.utils.DebugUtils;
import com.sun.jdi.BooleanValue;
import com.sun.jdi.ClassType;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.Value;

/**
 * Provides paginated access to the elements of an {@link Iterable} object in
 * the target application.
 * <p>
 * Elements are retrieved by iterating over the target object through JDI and
 * stored as they are loaded. This allows subsequent page requests to reuse
 * elements already retrieved.
 * </p>
 * <p>
 * Loading is performed asynchronously, and the current page request can be
 * terminated.
 * </p>
 *
 * @since 2.0
 */
public class IterableDataProvider implements TerminableDataProvider {
	private final UniversalElementRepresentation iterableRepresentation;
	private final InspectionHandlerContext inspectionHandlerContext;
	/**
	 * Stores retrieved iterable elements by their zero-based indices. Optional
	 * values allow null elements to be preserved.
	 */
	private final NavigableMap<Integer, Optional<Value>> elements = new ConcurrentSkipListMap<>();
	private final DebugEventCollector debugEventCollector = SimpleDebuggerEventCollector.instance();
	/**
	 * Maintains the index assigned to the next retrieved element.
	 */
	private final AtomicInteger order = new AtomicInteger(0);
	/**
	 * Indicates whether the iterable has been completely traversed.
	 */
	private final AtomicBoolean allElementsLoaded = new AtomicBoolean(false);
	/**
	 * Prevents concurrent execution of multiple background iteration tasks.
	 */
	private final AtomicBoolean readingInProgress = new AtomicBoolean(false);
	/**
	 * Indicates whether the current page request is active. Setting this flag to
	 * false stops background element retrieval.
	 */
	private final AtomicBoolean currentRequestActive = new AtomicBoolean(true);
	private ThreadReference threadReference;
	private ObjectReference iterator;
	private Method hasNextMethod;
	private Method nextMethod;
	private ClassType iteratorType;
	private Integer pageNumber;
	private volatile String totalPages = "calculating...";
	private volatile String totalEntries = "calculating...";
	private long dataProviderHolderId;

	private enum InitializationState {
		NOT_STARTED, IN_PROGRESS, SUCCESS, FAILED
	}

	private InitializationState initState = InitializationState.NOT_STARTED;

	public IterableDataProvider(long id, UniversalElementRepresentation iterableRepresentation,
			InspectionHandlerContext inspectionHandlerContext) {
		this.dataProviderHolderId = id;
		this.iterableRepresentation = iterableRepresentation;
		this.inspectionHandlerContext = inspectionHandlerContext;
	}

	/**
	 * Handles a request for a page of iterable elements.
	 * <p>
	 * If the requested page has not yet been loaded, element retrieval is started
	 * or resumed as necessary.
	 * </p>
	 *
	 * @param pageNumber the zero-based page number; {@code null} requests the first
	 *                   page
	 */
	@Override
	public void handlePageRequest(Integer pageNumber) {
		this.pageNumber = (pageNumber == null) ? 0 : pageNumber;
		DataProvider.jdiAccessLock.lock();
		try {
			if (initState == InitializationState.NOT_STARTED) {
				initState = InitializationState.IN_PROGRESS;
				initState = initiate() ? InitializationState.SUCCESS : InitializationState.FAILED;
			}
		} finally {
			DataProvider.jdiAccessLock.unlock();
		}
		currentRequestActive.set(true);
		if (readingInProgress.compareAndSet(false, true)) {
			iterateThroughIterable();
		}
		NavigableMap<Integer, Optional<Value>> selectedItems = waitForPageLoading();
		if (!currentRequestActive.get())
			return;
		ArrayPageDTO page = createPage(selectedItems);
		List<PairDTO<Integer, BreadCrumbDTO>> breadCrumbs = inspectionHandlerContext.getInspectionSeanceCache()
				.groupBreadCrumbsintoPairs();
		page.setBreadcrumbs(breadCrumbs);
		debugEventCollector.collectDebugEvent(new DebugEvent<>(
				SimpleDebuggerEventTypes.SimpleDebuggerEventType.DISPLAY_PAGE_OF_INSPECTABLE_ITERABLE, page));
		debugEventCollector.collectDebugEvent(
				new DebugEvent<>(SimpleDebuggerEventTypes.SimpleDebuggerEventType.CLOSE_LOADING_POPUP, null));
	}

	/**
	 * Creates a page DTO containing the elements retrieved for the requested page.
	 * <p>
	 * If no elements are available for the requested page, an empty page containing
	 * only the page header is returned.
	 * </p>
	 *
	 * @param selectedItems the retrieved elements
	 * @return the DTO representing the requested page
	 */
	private ArrayPageDTO createPage(NavigableMap<Integer, Optional<Value>> selectedItems) {
		Map<Integer, UniversalElementRepresentation> entries = new LinkedHashMap<>();
		for (Entry<Integer, Optional<Value>> entry : selectedItems.entrySet()) {
			Value value = entry.getValue().orElse(null);
			if (value instanceof ObjectReference objectReference) {
				UniversalElementRepresentation representation = UniversalElementRepresentation.builder()
						.objectReference(objectReference).referenceType(objectReference.referenceType())
						.elementName(DebugUtils.getObjectReferenceValueAsString(objectReference))
						.elementType(UniversalElementRepresentation.UniversalElementType.COLLECTION_ELEMENT)
						.valueCategory(DebugUtils.determineValueCategory(value))
						.value(DebugUtils.getObjectReferenceValueAsString(objectReference)).uniqueId(UUID.randomUUID())
						.build();
				entries.put(entry.getKey(), representation);
			} else {
				String valueText = value == null ? "<null>" : String.valueOf(value);
				UniversalElementRepresentation representation = UniversalElementRepresentation.builder()
						.objectReference(null).referenceType(null).elementName(valueText)
						.elementType(UniversalElementRepresentation.UniversalElementType.COLLECTION_ELEMENT)
						.valueCategory(DebugUtils.determineValueCategory(value)).value(valueText)
						.uniqueId(UUID.randomUUID()).build();
				entries.put(entry.getKey(), representation);
			}
		}
		int fromIndex = pageNumber * DebugUtils.PAGE_SIZE;
		int toIndex = Math.min(elements.size(), fromIndex + DebugUtils.PAGE_SIZE);
		String collectionType = iterableRepresentation.getObjectReference().referenceType().name();
		String elementType = elements.values().stream().filter(Optional::isPresent).map(Optional::get)
				.map(value -> value.type().name()).findFirst().orElse(null);
		ArrayPageDTO page = ArrayPageDTO.builder().objectId(iterableRepresentation.getObjectReferenceId())
				.elementName(iterableRepresentation.getElementName()).collectionType(collectionType)
				.elementType(elementType).totalElements(totalEntries).currentPage(pageNumber).totalPages(totalPages)
				.fromIndex(fromIndex).toIndex(toIndex).entries(entries).anchorTag(iterableRepresentation.getTag())
				.build();
		return page;
	}

	/**
	 * Iterates over the target {@link Iterable} object and retrieves its elements
	 * through JDI.
	 * <p>
	 * Each retrieved element is stored using its zero-based index, which is
	 * incremented as elements are retrieved. Null elements are also preserved.
	 * </p>
	 * <p>
	 * Iteration continues while the current page request is active and stops when
	 * all elements have been retrieved or the request is terminated. Once the
	 * iterable has been completely traversed, the provider updates the total number
	 * of elements and pages.
	 * </p>
	 */
	private void iterateThroughIterable() {
		if (allElementsLoaded.get()) {
			readingInProgress.set(false);
			return;
		}
		new Thread(() -> {
			try {
				while (currentRequestActive.get()) {
					Value hasNextVal;
					DataProvider.jdiAccessLock.lock();
					try {
						hasNextVal = iterator.invokeMethod(threadReference, hasNextMethod, Collections.emptyList(),
								ObjectReference.INVOKE_SINGLE_THREADED);
						if (!(hasNextVal instanceof BooleanValue bv)) {
							break;
						}
						if (!bv.value()) {
							allElementsLoaded.set(true);
							break;
						}
						Value next = iterator.invokeMethod(threadReference, nextMethod, Collections.emptyList(),
								ObjectReference.INVOKE_SINGLE_THREADED);
						if (next instanceof ObjectReference ref) {
							inspectionHandlerContext.getInspectionSeanceCache().getLoadedPieces().put(ref.uniqueID(),
									ref);
						}
						int index = order.getAndIncrement();
						elements.put(index, Optional.ofNullable(next));
					} catch (Exception ignored) {
						break;
					} finally {
						DataProvider.jdiAccessLock.unlock();
					}
				}
				if (allElementsLoaded.get()) {
					totalEntries = String.valueOf(elements.size());
					int total = Integer.parseInt(totalEntries);
					int pages = (total + DebugUtils.PAGE_SIZE - 1) / DebugUtils.PAGE_SIZE;
					totalPages = String.valueOf(pages);
				}
			} finally {
				readingInProgress.set(false);
			}
		}).start();
	}

	/**
	 * Initializes JDI access to the target {@link Iterable} object.
	 * <p>
	 * Obtains the iterator and resolves the {@code hasNext()} and {@code next()}
	 * methods required for element retrieval.
	 * </p>
	 *
	 * @return {@code true} if initialization succeeds; {@code false} otherwise
	 */
	private boolean initiate() {
		ReferenceType refType = iterableRepresentation.getObjectReference().referenceType();
		if (!(refType instanceof ClassType classType)) {
			return false;
		}
		boolean isIterable = classType.allInterfaces().stream().anyMatch(i -> "java.lang.Iterable".equals(i.name()));
		if (!isIterable) {
			return false;
		}
		threadReference = inspectionHandlerContext.getBreakpointEvent().thread();
		Method iteratorMethod = classType.concreteMethodByName("iterator", "()Ljava/util/Iterator;");
		if (iteratorMethod == null) {
			return false;
		}
		Value iteratorValue;
		try {
			iteratorValue = iterableRepresentation.getObjectReference().invokeMethod(threadReference, iteratorMethod,
					Collections.emptyList(), ObjectReference.INVOKE_SINGLE_THREADED);
		} catch (Exception e) {
			return false;
		}
		if (!(iteratorValue instanceof ObjectReference it)) {
			return false;
		}
		this.iterator = it;
		iteratorType = (ClassType) iterator.referenceType();
		hasNextMethod = iteratorType.concreteMethodByName("hasNext", "()Z");
		nextMethod = iteratorType.concreteMethodByName("next", "()Ljava/lang/Object;");
		return hasNextMethod != null && nextMethod != null;
	}

	/**
	 * Waits until the requested page has been loaded, all iterable elements have
	 * been retrieved, or the current request has been terminated.
	 */
	private NavigableMap<Integer, Optional<Value>> waitForPageLoading() {
		if (pageNumber == null) {
			pageNumber = 0;
		}
		NavigableMap<Integer, Optional<Value>> selected;
		int lastSentPageNumber = -1;
		while (currentRequestActive.get()) {
			selected = elements.subMap(pageNumber * DebugUtils.PAGE_SIZE, true,
					pageNumber * DebugUtils.PAGE_SIZE + DebugUtils.PAGE_SIZE, false);
			if (selected.size() == DebugUtils.PAGE_SIZE || allElementsLoaded.get()) {
				return selected;
			}
			try {
				Thread.sleep(250);
			} catch (InterruptedException ignored) {
			}
			int loadedPageNumber = elements.size() / DebugUtils.PAGE_SIZE;
			if (loadedPageNumber > lastSentPageNumber && loadedPageNumber < pageNumber) {
				debugEventCollector.collectDebugEvent(new DebugEvent<>(SimpleDebuggerEventType.SHOW_LOADING_POPUP,
						TripletDTO.of("Loading page: " + loadedPageNumber, loadedPageNumber, dataProviderHolderId)));
				lastSentPageNumber = loadedPageNumber;
			}
		}
		return Collections.emptyNavigableMap();
	}

	/**
	 * Terminates the currently active page request.
	 * <p>
	 * Elements already retrieved remain available for subsequent requests.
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
