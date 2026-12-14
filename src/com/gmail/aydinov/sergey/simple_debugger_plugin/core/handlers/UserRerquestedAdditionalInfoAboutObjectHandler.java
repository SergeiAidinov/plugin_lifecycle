package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation.Tag;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.UniversalElementType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.data_model.TargetApplicationRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.details.UserElementDetailDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.details.UserInstanceDetailsDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes.SimpleDebuggerEventType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.DebugEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.SimpleDebuggerEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.debug_event.DebugEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;

/**
 * Handles requests for additional information about objects in the target
 * application representation captured at a breakpoint.
 * <p>
 * The handler locates the requested object's representation in
 * {@link TargetApplicationRepresentation}, collects its related elements, and
 * organizes them into groups of fields and types, methods, and other elements.
 * </p>
 * <p>
 * The resulting information is published through the debug event collector for
 * display in the debugger UI.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class UserRerquestedAdditionalInfoAboutObjectHandler implements UIEventHandler {
	private final DebugEventCollector simpleDebugEventCollector = SimpleDebuggerEventCollector.instance();
	/** Element types assigned to the first group of additional information. */
	private static final EnumSet<UniversalElementType> firstGroup = EnumSet.of(UniversalElementType.INTERFACE,
			UniversalElementType.CLASS, UniversalElementType.ENUM, UniversalElementType.FIELD);
	/** Element types assigned to the second group of additional information. */
	private static final EnumSet<UniversalElementType> secondGroup = EnumSet.of(UniversalElementType.METHOD);

	public UserRerquestedAdditionalInfoAboutObjectHandler() {
		super();
	}

	/**
	 * Handles a request for additional information about an object.
	 *
	 * @param abstractUIEventContext        the context associated with the UI event
	 * @param abstractSimpleDebuggerUIEvent the event containing the representation
	 *                                      of the requested object
	 * @return {@code false} in all cases
	 */
	@SuppressWarnings("unchecked")
	@Override
	public boolean handle(HandlerContext abstractUIEventContext, AbstractUIEvent abstractSimpleDebuggerUIEvent) {
		UIEvent<InnerElementRepresentationDTO> userRequestedAdditionalInfo = (UIEvent<InnerElementRepresentationDTO>) abstractSimpleDebuggerUIEvent;
		provideAdditionalInfoAboutObject(userRequestedAdditionalInfo);
		return false;
	}

	/**
	 * Locates the requested object in the target application representation,
	 * collects its related elements, groups them by element type, and publishes the
	 * resulting details through the debug event collector.
	 * <p>
	 * The requested object is resolved differently depending on the type of the
	 * selected element. Fields are located by their tags, while map and collection
	 * elements are resolved using the unique ID of their associated object
	 * reference.
	 * </p>
	 *
	 * @param userRequestedAdditionalInfo the event containing the representation of
	 *                                    the selected element
	 */
	private void provideAdditionalInfoAboutObject(UIEvent<InnerElementRepresentationDTO> userRequestedAdditionalInfo) {
		InnerElementRepresentationDTO anchorElement = userRequestedAdditionalInfo.getPayload();
		Optional<UniversalElementRepresentation> topLevelElementOptional = Optional.empty();
		if (anchorElement.getElementType().equals(UniversalElementType.FIELD)) {
			topLevelElementOptional = TargetApplicationRepresentation.getInstance().getAllElements().stream()
					.filter(e -> Objects.equals(e.getTag(), anchorElement.getTag()))
					.map(e -> (UniversalElementRepresentation) e).findAny();
		} else if (anchorElement.getElementType().equals(UniversalElementType.MAP_ELEMENT)) {
			topLevelElementOptional = TargetApplicationRepresentation.getInstance().getAllElements().stream()
					.filter(e -> {
						if (Objects.nonNull(e.getObjectReference())) {
							return Objects.equals(String.valueOf(e.getObjectReference().uniqueID()),
									anchorElement.getAdditionalInfo());
						} else
							return false;
					}).map(e -> (UniversalElementRepresentation) e).findAny();
		} else if (anchorElement.getElementType().equals(UniversalElementType.COLLECTION_ELEMENT)) {
			topLevelElementOptional = TargetApplicationRepresentation.getInstance().getAllElements().stream()
					.filter(e -> {
						if (Objects.nonNull(e.getObjectReference())) {
							return Objects.equals(String.valueOf(e.getObjectReference().uniqueID()),
									anchorElement.getAdditionalInfo());
						} else
							return false;
					}).map(e -> (UniversalElementRepresentation) e).findAny();
		}
		if (topLevelElementOptional.isEmpty())
			return;
		UniversalElementRepresentation topLevelElement = topLevelElementOptional.get();
		Set<UniversalElementRepresentation> relevantElements = compileAdditionalInfo(topLevelElement);
		relevantElements.remove(topLevelElement);
		List<UniversalElementRepresentation> elements = new ArrayList<UniversalElementRepresentation>(relevantElements);
		Collections.sort(elements);
		Map<Integer, ArrayList<UserElementDetailDTO>> separatedIntoGroups = Map.of(1,
				new ArrayList<UserElementDetailDTO>(), 2, new ArrayList<UserElementDetailDTO>(), 3,
				new ArrayList<UserElementDetailDTO>());
		for (UniversalElementRepresentation element : elements) {
			UserElementDetailDTO userInstanceInnerElementInspectionDTO = new UserElementDetailDTO(
					element.getElementName(), element.getTypeOrReturnType(), element.getValue());
			if (firstGroup.contains(element.getElementType()))
				separatedIntoGroups.get(1).add(userInstanceInnerElementInspectionDTO);
			else if (secondGroup.contains(element.getElementType()))
				separatedIntoGroups.get(2).add(userInstanceInnerElementInspectionDTO);
			else
				separatedIntoGroups.get(3).add(userInstanceInnerElementInspectionDTO);
		}
		UserInstanceDetailsDTO userInstanceInspectionDTO = new UserInstanceDetailsDTO(anchorElement.getTag(),
				topLevelElement.getElementName(), anchorElement.getTypeOrReturnType(), separatedIntoGroups,
				anchorElement.getObjectId());
		simpleDebugEventCollector.collectDebugEvent(new DebugEvent<UserInstanceDetailsDTO>(
				SimpleDebuggerEventType.DISPLAY_ADDITIONAL_INFO_ABOUT_OBJECT_IN_INSPECTION_SEANCE,
				userInstanceInspectionDTO));
	}

	/**
	 * Collects the elements related to the specified top-level element.
	 * <p>
	 * Verifies that the element exists in the target application representation and
	 * retrieves its related elements.
	 * </p>
	 *
	 * @param topLevelElement the representation of the selected object
	 * @return a set of related element representations
	 */
	private Set<UniversalElementRepresentation> compileAdditionalInfo(UniversalElementRepresentation topLevelElement) {
		Set<UniversalElementRepresentation> selectedElements = new HashSet<>();
		UniversalElementRepresentation topLevelMatch = findElementByTag(topLevelElement.getTag());
		if (topLevelMatch == null) {
			return selectedElements;
		}
		selectedElements.addAll(compileRelatedElements(topLevelElement));
		return selectedElements;
	}

	/**
	 * Finds a universal element representation by its tag in the target application
	 * representation.
	 *
	 * @param tag the tag identifying the element
	 * @return the matching element representation, or {@code null} if no matching
	 *         element is found
	 */
	private UniversalElementRepresentation findElementByTag(Tag tag) {
		return TargetApplicationRepresentation.getInstance().getAllElements().stream().filter(Objects::nonNull)
				.filter(e -> Objects.equals(e.getTag(), tag)).filter(e -> e instanceof UniversalElementRepresentation)
				.map(e -> (UniversalElementRepresentation) e).findAny().orElse(null);
	}

	/**
	 * Collects elements related to the specified top-level element.
	 * <p>
	 * Retrieves elements whose parent ID matches the unique ID of the specified
	 * element, locates its parent class representation, and collects the methods
	 * belonging to that class.
	 * </p>
	 *
	 * @param topLevelElement the representation of the selected element
	 * @return a set containing the related elements and methods of the selected
	 *         element's class
	 */
	private Set<UniversalElementRepresentation> compileRelatedElements(UniversalElementRepresentation topLevelElement) {
		Set<UniversalElementRepresentation> selectedElements = new HashSet<>();
		List<UniversalElementRepresentation> iterationElements = TargetApplicationRepresentation.getInstance()
				.getAllElements().stream().filter(e -> e instanceof UniversalElementRepresentation)
				.filter(e -> Objects.equals(e.getTag().getParentId(), topLevelElement.getTag().getUniqueId()))
				.map(e -> (UniversalElementRepresentation) e).toList();
		selectedElements.addAll(iterationElements);
		Optional<UniversalElementRepresentation> classOfSelectedElementOptional = TargetApplicationRepresentation
				.getInstance().getAllElements().stream().filter(e -> e instanceof UniversalElementRepresentation)
				.filter(e -> Objects.equals(e.getTag().getUniqueId(), topLevelElement.getTag().getParentId()))
				.map(e -> (UniversalElementRepresentation) e).findAny();
		UniversalElementRepresentation classOfSelectedElement = classOfSelectedElementOptional.get();
		List<UniversalElementRepresentation> methodsOfSelectedElement = TargetApplicationRepresentation.getInstance()
				.getAllElements().stream().filter(e -> e instanceof UniversalElementRepresentation)
				.filter(e -> Objects.equals(e.getTag().getParentId(), classOfSelectedElement.getTag().getUniqueId()))
				.map(e -> (UniversalElementRepresentation) e)
				.filter(e -> Objects.equals(e.getElementType(), UniversalElementType.METHOD)).toList();
		selectedElements.addAll(methodsOfSelectedElement);
		return selectedElements;
	}
}
