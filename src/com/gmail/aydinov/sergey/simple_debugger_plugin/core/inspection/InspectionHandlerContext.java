package com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.InspectionSeanceCache;
import com.sun.jdi.StackFrame;
import com.sun.jdi.event.BreakpointEvent;

/**
 * Provides a handler context for operations within an Inspection Seance.
 * <p>
 * Extends {@link DebugHandlerContext} with access to the
 * {@link InspectionSeanceCache}, which stores data associated with the
 * Inspection Seance.
 * </p>
 * <p>
 * In addition to providing access to the cache, this context allows handlers to
 * change the current header position in the inspection history.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class InspectionHandlerContext extends DebugHandlerContext {
	private final InspectionSeanceCache inspectionSeanceCache;

	/**
	 * Creates an inspection handler context for the specified stack frame,
	 * breakpoint event, and inspection cache.
	 *
	 * @param frame                 the current stack frame
	 * @param breakpointEvent       the breakpoint event associated with the current
	 *                              suspension of the target application
	 * @param inspectionSeanceCache the cache associated with the Inspection Seance
	 */
	public InspectionHandlerContext(StackFrame frame, BreakpointEvent breakpointEvent,
			InspectionSeanceCache inspectionSeanceCache) {
		super(frame, breakpointEvent);
		this.inspectionSeanceCache = inspectionSeanceCache;
	}

	public InspectionSeanceCache getInspectionSeanceCache() {
		return inspectionSeanceCache;
	}

	/**
	 * Sets the current header position in the inspection history.
	 *
	 * @param order the position to set
	 */
	public void setHeaderOrder(int order) {
		inspectionSeanceCache.setHeadPosition(order);
	}
}