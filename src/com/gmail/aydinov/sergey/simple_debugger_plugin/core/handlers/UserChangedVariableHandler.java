package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import java.util.Objects;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.TargetVirtualMachineRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.DebugHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.UserChangedVariableEventDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.utils.DebugUtils;
import com.sun.jdi.LocalVariable;
import com.sun.jdi.StackFrame;
import com.sun.jdi.Value;

/**
 * Handles requests to modify local variables in the target application.
 * <p>
 * Locates the requested variable among the visible variables of the current
 * stack frame, converts the supplied string value into a JDI value, and assigns
 * it to the variable.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class UserChangedVariableHandler implements UIEventHandler {
	/**
	 * Handles a request to change a local variable in the current stack frame.
	 *
	 * @param abstractUIEventContext the context of the current Debug Session
	 * @param abstractUIEvent        the event containing the variable modification
	 *                               request
	 * @return {@code true} after invoking the variable update operation
	 */
	@Override
	@SuppressWarnings("unchecked")
	public boolean handle(HandlerContext abstractUIEventContext, AbstractUIEvent abstractUIEvent) {
		DebugHandlerContext debugSessionUIEventContext = (DebugHandlerContext) abstractUIEventContext;
		UIEvent<UserChangedVariableEventDTO> userChangedVariableEvent = (UIEvent<UserChangedVariableEventDTO>) abstractUIEvent;
		updateLocalVariable(userChangedVariableEvent, debugSessionUIEventContext.getFrame());
		return true;
	}

	/**
	 * Updates a local variable in the specified stack frame.
	 * <p>
	 * Searches for a visible variable with the name supplied in the event,
	 * converts the new value into a JDI value, and assigns it to the variable.
	 * If no matching variable is found or an exception occurs, the method
	 * returns without propagating the failure.
	 * </p>
	 *
	 * @param userChangedVariableEventDTO the event containing the variable
	 *                                     name and new value
	 * @param currentFrame                 the stack frame containing the variable
	 */
	private void updateLocalVariable(UIEvent<UserChangedVariableEventDTO> userChangedVariableEventDTO,
			StackFrame currentFrame) {
		try {
			LocalVariable localVariable = currentFrame.visibleVariables().stream()
					.filter(v -> v.name().equals(userChangedVariableEventDTO.getPayload().getName())).findFirst()
					.orElse(null);
			if (Objects.isNull(localVariable))
				return;
			Value value = DebugUtils.createJdiValueFromString(
					TargetVirtualMachineRepresentation.getInstance().getVirtualMachine(), localVariable,
					userChangedVariableEventDTO.getPayload().getNewValue().toString());
			currentFrame.setValue(localVariable, value);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
