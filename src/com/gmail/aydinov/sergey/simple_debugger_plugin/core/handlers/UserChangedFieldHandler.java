package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.TargetVirtualMachineRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.data_model.TargetApplicationRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.DebugHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.UserChangedFieldEventDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.logging.SimpleDebuggerLogger;
import com.gmail.aydinov.sergey.simple_debugger_plugin.ui.window.SimpleDebugerWindowsManager;
import com.gmail.aydinov.sergey.simple_debugger_plugin.utils.DebugUtils;
import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.ClassType;
import com.sun.jdi.Field;
import com.sun.jdi.InvalidTypeException;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.StackFrame;
import com.sun.jdi.Value;
import com.sun.jdi.event.BreakpointEvent;

/**
 * Handles requests to modify field values in the target application.
 * <p>
 * The handler uses the target application snapshot to locate the field and its
 * associated object reference. It first attempts to update the field directly
 * and, if that attempt fails, tries to resolve the field through its parent
 * object.
 * </p>
 * <p>
 * Field values are converted from their string representation into JDI values
 * before being assigned to the corresponding fields in the target JVM.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class UserChangedFieldHandler implements UIEventHandler {
	/**
	 * Handles a request to change a field value in the target application.
	 * <p>
	 * Attempts to update the field using its associated object reference. If this
	 * attempt is unsuccessful, delegates the operation to
	 * {@link #updateObjectField(UserChangedFieldEventDTO, StackFrame, BreakpointEvent)}.
	 * </p>
	 *
	 * @param abstractUIEventContext the context of the current Debug Session
	 * @param abstractUIEvent        the event containing the field modification
	 *                               request
	 * @return {@code true} if the field value was successfully updated;
	 *         {@code false} otherwise
	 */
	@Override
	@SuppressWarnings("unchecked")
	public boolean handle(HandlerContext abstractUIEventContext, AbstractUIEvent abstractUIEvent) {
		DebugHandlerContext debugSessionUIEventContext = (DebugHandlerContext) abstractUIEventContext;
		UIEvent<UserChangedFieldEventDTO> event = (UIEvent<UserChangedFieldEventDTO>) abstractUIEvent;
		UserChangedFieldEventDTO payload = event.getPayload();
		boolean shouldUpdateUi = false;
		// First, try to modify a primitive value or a string.
		shouldUpdateUi = updatePrimitiveField(payload, debugSessionUIEventContext.getFrame(),
				debugSessionUIEventContext.getBreakpointEvent());
		if (shouldUpdateUi)
			return shouldUpdateUi;
		else
			return updateObjectField(payload, debugSessionUIEventContext.getFrame(),
					debugSessionUIEventContext.getBreakpointEvent());
	}

	// ------------------- Primitive values -------------------
	/**
	 * Attempts to update a field using the object reference associated with its
	 * representation in the target application snapshot.
	 * <p>
	 * Locates the field representation by its tag, obtains the target object
	 * reference either directly or through its parent object, converts the supplied
	 * string value into a JDI value, and assigns it to the field.
	 * </p>
	 *
	 * @param fieldEvent      the field modification request
	 * @param currentFrame    the current stack frame
	 * @param breakpointEvent the breakpoint event associated with the current Debug
	 *                        Session
	 * @return {@code true} if the field was successfully updated; {@code false}
	 *         otherwise
	 */
	private boolean updatePrimitiveField(UserChangedFieldEventDTO fieldEvent, StackFrame currentFrame,
			BreakpointEvent breakpointEvent) {
		Optional<UniversalElementRepresentation> elementOptional = TargetApplicationRepresentation.getInstance()
				.getTargetApplicationSnapshot().getSecond().values().stream()
				.filter(e -> e instanceof UniversalElementRepresentation).map(e -> (UniversalElementRepresentation) e)
				.filter(e -> Objects.equals(e.getTag(), fieldEvent.getTag())).findAny();
		if (elementOptional.isEmpty())
			return false;
		UniversalElementRepresentation element = elementOptional.get();
		ObjectReference targetObject = element.getObjectReference();
		// If the object is unavailable, try its parent.
		if (targetObject == null) {
			targetObject = findParentObject(fieldEvent.getTag().getParentId());
			if (targetObject == null)
				return false;
		}
		ReferenceType type = targetObject.referenceType();
		Field field = type.fieldByName(element.getElementName());
		if (field == null)
			return false;
		try {
			// Try to create a JDI Value using DebugUtils.
			Value newValue = DebugUtils.createJdiObjectFromString(
					TargetVirtualMachineRepresentation.getInstance().getVirtualMachine(), field.type(),
					fieldEvent.getNewValue(), breakpointEvent.thread());
			if (newValue == null)
				return false;
			targetObject.setValue(field, newValue);
			return true;
		} catch (InvalidTypeException | ClassNotLoadedException e) {
			SimpleDebuggerLogger.error("Failed to update primitive field " + field.name(), e);
			return false;
		}
	}

	// ------------------- Class fields -------------------
	/**
	 * Attempts to update a field by resolving its parent object and reference type
	 * from the target application snapshot.
	 * <p>
	 * Converts the supplied string value into a JDI value and assigns it to the
	 * corresponding field. Final fields cannot be modified. Static fields are
	 * updated through their declaring class type, while instance fields are updated
	 * through their parent object.
	 * </p>
	 *
	 * @param fieldEvent      the field modification request
	 * @param currentFrame    the current stack frame
	 * @param breakpointEvent the breakpoint event associated with the current Debug
	 *                        Session
	 * @return {@code true} if the field was successfully updated; {@code false}
	 *         otherwise
	 */
	private boolean updateObjectField(UserChangedFieldEventDTO fieldEvent, StackFrame currentFrame,
			BreakpointEvent breakpointEvent) {
		List<AbstractElementRepresentation> allElements = new ArrayList<AbstractElementRepresentation>(
				TargetApplicationRepresentation.getInstance().getTargetApplicationSnapshot().getFirst().values());
		allElements.addAll(
				TargetApplicationRepresentation.getInstance().getTargetApplicationSnapshot().getSecond().values());
		Optional<UniversalElementRepresentation> fieldToBeChangedOptional = allElements.stream()
				.filter(e -> e instanceof UniversalElementRepresentation).map(e -> (UniversalElementRepresentation) e)
				.filter(e -> Objects.equals(e.getTag(), fieldEvent.getTag())).findAny();
		if (fieldToBeChangedOptional.isEmpty())
			return false;
		UniversalElementRepresentation fieldToBeChanged = fieldToBeChangedOptional.get();
		Optional<ObjectReference> parentInstanceOptional = allElements.stream()
				.filter(e -> e instanceof UniversalElementRepresentation).map(e -> (UniversalElementRepresentation) e)
				.filter(e -> Objects.equals(fieldToBeChanged.getTag().getParentId(), e.getTag().getUniqueId()))
				.map(e -> e.getObjectReference()).findAny();
		Optional<ReferenceType> parentTypeOpt = allElements.stream()
				.filter(e -> e instanceof UniversalElementRepresentation).map(e -> (UniversalElementRepresentation) e)
				.filter(e -> Objects.equals(fieldToBeChanged.getTag().getParentId(), e.getTag().getUniqueId()))
				.map(e -> e.getReferenceType()).findAny();
		if (parentInstanceOptional.isEmpty() || parentTypeOpt.isEmpty())
			return false;
		ObjectReference parentInstance = parentInstanceOptional.get();
		ReferenceType parentType = parentTypeOpt.get();
		Field field = parentType.fieldByName(fieldToBeChanged.getElementName());
		if (Objects.isNull(field))
			return false;
		Value value = null;
		try {
			value = DebugUtils.createJdiObjectFromString(
					TargetVirtualMachineRepresentation.getInstance().getVirtualMachine(), field.type(),
					fieldEvent.getNewValue(), currentFrame.thread());
			if (Modifier.isFinal(field.modifiers())) {
				SimpleDebugerWindowsManager.instance().getOrCreateMainWindow().showError("Field Modification Error",
						"Cannot modify a final field.");
				return false;
			} else if (Modifier.isStatic(field.modifiers()) && parentType instanceof ClassType classType) {
				classType.setValue(field, value);
			} else {
				parentInstance.setValue(field, value);
			}
		} catch (Exception e) {
			SimpleDebugerWindowsManager.instance().getOrCreateMainWindow().showError("Field Modification Error",
					"Cannot modify a field.");
			return false;
		}
		return true;
	}

	// ------------------- Helper methods -------------------
	/**
	 * Finds the parent object reference in the target application snapshot using
	 * its unique identifier.
	 *
	 * @param uuid the unique identifier of the parent object
	 * @return the corresponding object reference, or {@code null} if no matching
	 *         object reference is found
	 */
	private ObjectReference findParentObject(UUID uuid) {
		return TargetApplicationRepresentation.getInstance().getTargetApplicationSnapshot().getSecond().values()
				.stream().filter(e -> e instanceof UniversalElementRepresentation)
				.map(e -> (UniversalElementRepresentation) e)
				.filter(e -> Objects.equals(e.getTag().getUniqueId(), uuid))
				.map(UniversalElementRepresentation::getObjectReference).filter(Objects::nonNull).findAny()
				.orElse(null);
	}
}
