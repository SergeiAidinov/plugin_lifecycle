package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.TargetVirtualMachineRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.DebuggerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.DebuggerContext.SimpleDebuggerStatus;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.logging.SimpleDebuggerLogger;

/**
 * Handles the event triggered when the user closes the debug window.
 * <p>
 * Stops the Debug Session by setting the debugger status to
 * {@link SimpleDebuggerStatus#DEBUGGER_STOPPED} and disposes of the target
 * virtual machine.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class UserClosedDebugWindowHandler implements UIEventHandler {
	/**
	 * Handles the event triggered when the user closes the debug window.
	 * <p>
	 * Stops the Debug Session by setting the debugger status to
	 * {@link SimpleDebuggerStatus#DEBUGGER_STOPPED} and disposes of the target
	 * virtual machine.
	 * </p>
	 *
	 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
	 *         sergey.aydinov@gmail.com</a> <br>
	 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
	 *         https://www.linkedin.com/in/sergei-aidinov/</a>
	 */
	@Override
	public boolean handle(HandlerContext abstractUIEventContext, AbstractUIEvent abstractSimpleDebuggerUIEvent) {
		SimpleDebuggerLogger.info("User closed debug window → stopping debug session");
		DebuggerContext.context().setStatus(SimpleDebuggerStatus.DEBUGGER_STOPPED);
		TargetVirtualMachineRepresentation.getInstance().getVirtualMachine().dispose();
		return false;
	}
}
