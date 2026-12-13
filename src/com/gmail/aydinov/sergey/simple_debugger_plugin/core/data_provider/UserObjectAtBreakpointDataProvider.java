package com.gmail.aydinov.sergey.simple_debugger_plugin.core.data_provider;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation.Tag;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.UniversalElementType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.data_model.TargetApplicationRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.InspectionHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.SimpleDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection.UserObjectPageDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes.SimpleDebuggerEventType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.DebugEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.SimpleDebuggerEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.debug_event.DebugEvent;
import com.sun.jdi.ObjectReference;

/**
 * Provides an initial representation of an object when an Inspection Seance is
 * initiated from the target application snapshot.
 * <p>
 * When the target application is suspended at a breakpoint, a user can navigate
 * into an object field and initiate an Inspection Seance for the referenced
 * object. This provider locates the object's existing representation in
 * {@link TargetApplicationRepresentation}, using the snapshot captured at the
 * breakpoint.
 * </p>
 * <p>
 * The provider collects the object's fields and the methods belonging to its
 * class representation, combines them into a page DTO, and publishes the
 * resulting page.
 * </p>
 * <p>
 * The page is built lazily and cached for subsequent element requests.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class UserObjectAtBreakpointDataProvider implements SimpleDataProvider {
	/**
	 * The DTO identifying the object for which the page is requested.
	 */
	private final InnerElementRepresentationDTO anchor;
	private final InspectionHandlerContext inspectionHandlerContext;
	private final DebugEventCollector debugEventCollector = SimpleDebuggerEventCollector.instance();
	private UserObjectPageDTO cachedPage;
	private long dataProviderHolderId;

	/**
	 * Creates a data provider for the object identified by the specified anchor.
	 *
	 * @param anchor         the DTO identifying the object in the target
	 *                       application snapshot
	 * @param handlerContext the context of the current Inspection Seance
	 * @throws NullPointerException if {@code anchor} or {@code handlerContext} is
	 *                              {@code null}
	 * @throws ClassCastException   if {@code handlerContext} is not an
	 *                              {@link InspectionHandlerContext}
	 */
	public UserObjectAtBreakpointDataProvider(InnerElementRepresentationDTO anchor, HandlerContext handlerContext) {
		this.anchor = Objects.requireNonNull(anchor, "anchor");
		this.inspectionHandlerContext = (InspectionHandlerContext) Objects.requireNonNull(handlerContext,
				"handlerContext");
	}

	/**
	 * Handles a request to display the object page.
	 * <p>
	 * Builds the page on the first request and reuses the cached page for
	 * subsequent requests. Before publishing the page, updates its breadcrumbs
	 * using the current Inspection Seance cache.
	 * </p>
	 * <p>
	 * If the object representation cannot be found in the target application
	 * snapshot, no event is published.
	 * </p>
	 *
	 * @param innerElementRepresentationDTO the requested element
	 */
	@Override
	public void handleElementRequest(InnerElementRepresentationDTO innerElementRepresentationDTO) {
		if (cachedPage == null) {
			cachedPage = buildPage();
		}
		if (cachedPage == null) {
			return;
		}
		cachedPage.setBreadcrumbs(inspectionHandlerContext.getInspectionSeanceCache().groupBreadCrumbsintoPairs());
		debugEventCollector.collectDebugEvent(
				new DebugEvent<>(SimpleDebuggerEventType.DISPLAY_PAGE_OF_INSPECTABLE_USER_OBJECT, cachedPage));
	}

	/**
	 * Builds a page DTO for the object identified by the anchor.
	 * <p>
	 * Locates the object's representation in the target application snapshot,
	 * collects its fields and class methods, and combines them into the page
	 * entries.
	 * </p>
	 *
	 * @return the constructed page DTO, or {@code null} if the object
	 *         representation cannot be found
	 */
	private UserObjectPageDTO buildPage() {
		UniversalElementRepresentation objectRepresentation = findObjectRepresentation(anchor);
		if (objectRepresentation == null) {
			return null;
		}
		List<InnerElementRepresentationDTO> fields = findObjectFields(objectRepresentation);
		List<InnerElementRepresentationDTO> methods = findClassMethods(objectRepresentation);
		List<InnerElementRepresentationDTO> entries = mergeEntries(fields, methods);
		return UserObjectPageDTO.builder().elementName(objectRepresentation.getElementName())
				.elementType(objectRepresentation.getTypeOrReturnType())
				.classType(objectRepresentation.getTypeOrReturnType()).objectId(getObjectId(objectRepresentation))
				.entries(entries).anchorTag(objectRepresentation.getTag()).build();
	}

	/**
	 * Finds the object representation corresponding to the specified anchor.
	 * <p>
	 * First attempts to locate the representation by matching its {@link Tag}. If
	 * no match is found, uses the JDI object unique ID.
	 * </p>
	 *
	 * @param anchor the DTO identifying the object
	 * @return the matching object representation, or {@code null} if no
	 *         representation is found
	 */
	private UniversalElementRepresentation findObjectRepresentation(InnerElementRepresentationDTO anchor) {
		List<UniversalElementRepresentation> elements = getUniversalElements();
		Tag anchorTag = anchor.getTag();
		if (anchorTag != null) {
			for (UniversalElementRepresentation element : elements) {
				Tag elementTag = element.getTag();
				if (Objects.equals(elementTag, anchorTag)) {
					return element;
				}
			}
		}
		Long objectId = anchor.getObjectId();
		if (objectId != null) {
			for (UniversalElementRepresentation element : elements) {
				ObjectReference reference = element.getObjectReference();
				if (reference != null && Objects.equals(reference.uniqueID(), objectId)) {
					return element;
				}
			}
		}
		return null;
	}

	/**
	 * Finds the fields belonging to the specified object representation.
	 * <p>
	 * A field is associated with the object when its tag's parent ID matches the
	 * object's tag unique ID. Object references held by the fields are also
	 * registered in the Inspection Seance cache.
	 * </p>
	 *
	 * @param object the object representation whose fields are requested
	 * @return the object's fields, or an empty list if the object has no tag
	 */
	private List<InnerElementRepresentationDTO> findObjectFields(UniversalElementRepresentation object) {
		Tag objectTag = object.getTag();
		if (objectTag == null) {
			return List.of();
		}
		return getUniversalElements().stream().filter(this::isField).filter(element -> element.getTag() != null)
				.filter(element -> Objects.equals(element.getTag().getParentId(), objectTag.getUniqueId()))
				.peek(element -> {
					ObjectReference reference = element.getObjectReference();
					if (reference != null) {
						inspectionHandlerContext.getInspectionSeanceCache().getLoadedPieces().put(reference.uniqueID(),
								reference);
					}
				}).map(InnerElementRepresentationDTO.InnerElementRepresentationDTOFactory::fromElement).toList();
	}

	/**
	 * Finds the methods belonging to the class of the specified object.
	 * <p>
	 * Locates root class representations with matching additional information and
	 * collects their method elements using the parent-child relationship defined by
	 * {@link Tag}.
	 * </p>
	 *
	 * @param object the object whose class methods are requested
	 * @return the methods belonging to the matching class representations, or an
	 *         empty list if no matching class representation is found
	 */
	private List<InnerElementRepresentationDTO> findClassMethods(UniversalElementRepresentation object) {
		String classAdditionalInfo = object.getAdditionalInfo();
		if (classAdditionalInfo == null) {
			return List.of();
		}
		/*
		 * First, find the class representation.
		 */
		List<UniversalElementRepresentation> classRepresentations = getUniversalElements().stream()
				.filter(this::isRootClassElement)
				.filter(element -> Objects.equals(element.getAdditionalInfo(), classAdditionalInfo)).toList();
		if (classRepresentations.isEmpty()) {
			return List.of();
		}
		/*
		 * Then, collect the methods of each matching class.
		 */
		List<InnerElementRepresentationDTO> result = new ArrayList<>();
		for (UniversalElementRepresentation classRepresentation : classRepresentations) {
			Tag classTag = classRepresentation.getTag();
			if (classTag == null) {
				continue;
			}
			getUniversalElements().stream().filter(this::isMethod).filter(element -> element.getTag() != null)
					.filter(element -> Objects.equals(element.getTag().getParentId(), classTag.getUniqueId()))
					.map(InnerElementRepresentationDTO.InnerElementRepresentationDTOFactory::fromElement)
					.forEach(result::add);
		}
		return result.stream().distinct().toList();
	}

	/**
	 * Combines field and method entries into a single list, removing duplicates.
	 * Field entries precede method entries in the resulting list.
	 *
	 * @param fields  the field entries
	 * @param methods the method entries
	 * @return the combined list of distinct entries
	 */
	private List<InnerElementRepresentationDTO> mergeEntries(List<InnerElementRepresentationDTO> fields,
			List<InnerElementRepresentationDTO> methods) {
		List<InnerElementRepresentationDTO> result = new ArrayList<>(fields.size() + methods.size());
		result.addAll(fields);
		result.addAll(methods);
		return result.stream().distinct().toList();
	}

	/**
	 * Retrieves all {@link UniversalElementRepresentation} instances from the
	 * target application snapshot.
	 *
	 * @return the universal element representations contained in the snapshot
	 */
	private List<UniversalElementRepresentation> getUniversalElements() {
		return TargetApplicationRepresentation.getInstance().getAllElements().stream()
				.filter(UniversalElementRepresentation.class::isInstance)
				.map(UniversalElementRepresentation.class::cast).toList();
	}

	private boolean isField(UniversalElementRepresentation element) {
		return element.getElementType() == UniversalElementType.FIELD;
	}

	private boolean isMethod(UniversalElementRepresentation element) {
		return element.getElementType() == UniversalElementType.METHOD;
	}

	/**
	 * Determines whether the specified element represents a root class element.
	 *
	 * @param element the element to check
	 * @return {@code true} if the element has a tag with no parent ID;
	 *         {@code false} otherwise
	 */
	private boolean isRootClassElement(UniversalElementRepresentation element) {
		return element.getTag() != null && element.getTag().getParentId() == null;
	}

	/**
	 * Retrieves the unique ID of the JDI object reference associated with the
	 * specified element.
	 *
	 * @param element the element whose object reference is examined
	 * @return the JDI object unique ID, or {@code null} if the element has no
	 *         object reference
	 */
	private Long getObjectId(UniversalElementRepresentation element) {
		ObjectReference reference = element.getObjectReference();
		return reference != null ? reference.uniqueID() : null;
	}

	@Override
	public long getDataProviderHolderId() {
		return dataProviderHolderId;
	}
}