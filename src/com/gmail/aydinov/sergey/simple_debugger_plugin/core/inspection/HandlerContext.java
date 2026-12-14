package com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection;

import com.sun.jdi.StackFrame;
import com.sun.jdi.event.BreakpointEvent;

/**
 * Provides a base context for handling events associated with a breakpoint.
 * <p>
 * Stores the current stack frame and the breakpoint event, making them
 * available to event handlers through accessor methods.
 * </p>
 * <p>
 * Concrete handler contexts can extend this class to provide additional context
 * required by specific event handling operations.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public abstract class HandlerContext {
	/** The stack frame at which the target application is suspended. */
	private final StackFrame frame;
	/** The breakpoint event associated with the current suspension. */
	private final BreakpointEvent breakpointEvent;

	/**
	 * Creates a handler context for the specified stack frame and breakpoint event.
	 *
	 * @param frame           the current stack frame
	 * @param breakpointEvent the breakpoint event associated with the current
	 *                        suspension of the target application
	 */
	protected HandlerContext(StackFrame frame, BreakpointEvent breakpointEvent) {
		this.frame = frame;
		this.breakpointEvent = breakpointEvent;
	}

	public StackFrame getFrame() {
		return frame;
	}

	public BreakpointEvent getBreakpointEvent() {
		return breakpointEvent;
	}
}