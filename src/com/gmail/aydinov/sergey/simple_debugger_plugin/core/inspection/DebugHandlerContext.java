package com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection;

import com.sun.jdi.StackFrame;
import com.sun.jdi.event.BreakpointEvent;

/**
 * Provides a handler context exclusively for operations within a Debug Session.
 * <p>
 * Extends {@link HandlerContext} without adding additional state or behavior.
 * This context is used by debug event handlers and is not associated with an
 * Inspection Seance.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class DebugHandlerContext extends HandlerContext {
	/**
	 * Creates a debug handler context for the specified stack frame and breakpoint
	 * event.
	 *
	 * @param frame           the current stack frame
	 * @param breakpointEvent the breakpoint event associated with the current
	 *                        suspension of the target application
	 */
	public DebugHandlerContext(StackFrame frame, BreakpointEvent breakpointEvent) {
		super(frame, breakpointEvent);
	}
}