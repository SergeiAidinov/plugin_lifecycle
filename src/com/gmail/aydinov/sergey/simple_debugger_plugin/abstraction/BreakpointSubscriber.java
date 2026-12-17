package com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction;

import org.eclipse.debug.core.model.IBreakpoint;

/**
 * Defines the contract for components that receive notifications about
 * breakpoint changes.
 *
 * <p>
 * Implementations are notified when a breakpoint is added, deleted, or changed.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public interface BreakpointSubscriber {
	/**
	 * Notifies the subscriber that a breakpoint has been added.
	 *
	 * @param iBreakpoint the added breakpoint
	 */
	void addBreakepoint(IBreakpoint iBreakpoint);

	/**
	 * Notifies the subscriber that a breakpoint has been deleted.
	 *
	 * @param iBreakpoint the deleted breakpoint
	 */
	void deleteBreakepoint(IBreakpoint iBreakpoint);

	/**
	 * Notifies the subscriber that a breakpoint has changed.
	 *
	 * @param iBreakpoint the changed breakpoint
	 */
	void changeBreakpoint(IBreakpoint iBreakpoint);
}