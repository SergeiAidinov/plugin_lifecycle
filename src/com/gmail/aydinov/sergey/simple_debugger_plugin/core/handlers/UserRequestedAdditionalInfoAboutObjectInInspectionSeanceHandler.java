package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import java.util.ArrayList;
import java.util.Map;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.InspectionHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.DataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.details.UserElementDetailDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.details.UserInstanceDetailsDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes.SimpleDebuggerEventType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.DebugEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.SimpleDebuggerEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.debug_event.DebugEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;

import com.sun.jdi.Field;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.Value;

/**
 * Handles requests for additional information about an object during an
 * Inspection Seance.
 * <p>
 * Retrieves the object's JDI reference from the Inspection Seance cache,
 * collects information about its fields and methods, and publishes the
 * resulting details through the debug event collector.
 * </p>
 * <p>
 * Access to the JDI API is synchronized using
 * {@link DataProvider#jdiAccessLock}.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class UserRequestedAdditionalInfoAboutObjectInInspectionSeanceHandler implements UIEventHandler {
	private final DebugEventCollector debugEventCollector = SimpleDebuggerEventCollector.instance();

	/**
	 * Handles a request for additional information about an object.
	 * <p>
	 * Retrieves the object's JDI reference from the Inspection Seance cache,
	 * compiles its additional information, and publishes the result as a debug
	 * event. The JDI access lock is held while the object is inspected.
	 * </p>
	 *
	 * @param context the context of the current Inspection Seance
	 * @param event   the event containing the representation of the object for
	 *                which additional information is requested
	 * @return {@code false} in all cases
	 */
	@Override
	public boolean handle(HandlerContext context, AbstractUIEvent event) {
		InspectionHandlerContext inspectionContext = (InspectionHandlerContext) context;
		@SuppressWarnings("unchecked")
		UIEvent<InnerElementRepresentationDTO> uiEvent = (UIEvent<InnerElementRepresentationDTO>) event;
		InnerElementRepresentationDTO anchorElement = uiEvent.getPayload();
		Long objectId = anchorElement.getObjectId();
		if (objectId == null) {
			return false;
		}
		DataProvider.jdiAccessLock.lock();
		try {
			ObjectReference objectReference = inspectionContext.getInspectionSeanceCache().getLoadedPieces()
					.get(objectId);
			if (objectReference == null) {
				System.err.println("Object not found in inspection cache. ID: " + objectId);
				return false;
			}
			UserInstanceDetailsDTO details = compileAdditionalInfo(anchorElement, objectReference);
			debugEventCollector.collectDebugEvent(new DebugEvent<>(
					SimpleDebuggerEventType.DISPLAY_ADDITIONAL_INFO_ABOUT_OBJECT_IN_INSPECTION_SEANCE, details));
		} finally {
			DataProvider.jdiAccessLock.unlock();
		}
		return false;
	}

	/**
	 * Collects additional information about an object using its JDI reference.
	 * <p>
	 * Retrieves the values and type names of the object's fields, including static
	 * fields, and collects method signatures, excluding methods filtered out by
	 * {@code DebugUtils.shouldSkipMethod()}. Individual fields or methods that
	 * cannot be inspected are skipped.
	 * </p>
	 *
	 * @param anchorElement   the representation of the object in the UI
	 * @param objectReference the JDI reference to the inspected object
	 * @return a DTO containing the object's additional information
	 */
	private UserInstanceDetailsDTO compileAdditionalInfo(InnerElementRepresentationDTO anchorElement,
			ObjectReference objectReference) {
		Map<Integer, ArrayList<UserElementDetailDTO>> groups = Map.of(1, new ArrayList<>(), 2, new ArrayList<>(), 3,
				new ArrayList<>());
		ReferenceType referenceType = objectReference.referenceType();
		// FIELDS
		for (Field field : referenceType.allFields()) {
			try {
				Value value = field.isStatic() ? referenceType.getValue(field) : objectReference.getValue(field);
				groups.get(1).add(new UserElementDetailDTO(field.name(), field.typeName(), String.valueOf(value)));
			} catch (Exception exception) {
				System.err.println("Unable to inspect field " + field.name() + ": " + exception);
			}
		}
		// METHODS
		for (Method method : referenceType.methods()) {
			if (com.gmail.aydinov.sergey.simple_debugger_plugin.utils.DebugUtils.shouldSkipMethod(method)) {
				continue;
			}
			try {
				String returnType = method.returnTypeName();
				String parameters = String.join(", ", method.argumentTypeNames());
				groups.get(2).add(new UserElementDetailDTO(method.name() + "()", returnType,
						returnType + " " + method.name() + "(" + parameters + ")"));
			} catch (Exception exception) {
				System.err.println("Unable to inspect method " + method.name() + ": " + exception);
			}
		}
		return new UserInstanceDetailsDTO(anchorElement.getTag(), anchorElement.getElementName(),
				anchorElement.getTypeOrReturnType(), groups, objectReference.uniqueID());
	}
}
