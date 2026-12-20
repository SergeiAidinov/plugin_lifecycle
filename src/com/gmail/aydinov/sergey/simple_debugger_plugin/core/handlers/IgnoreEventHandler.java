package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.logging.SimpleDebuggerLogger;

/**
 * Handles UI events that are intentionally ignored.
 * <p>
 * Logs the ignored event and returns {@code false} without performing any
 * further processing.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class IgnoreEventHandler implements UIEventHandler {
	/**
	 * Logs the specified event as intentionally ignored.
	 *
	 * @param uiEventContext                the context associated with the UI event
	 * @param abstractSimpleDebuggerUIEvent the event to be ignored
	 * @return {@code false} in all cases
	 */
	@Override
	public boolean handle(HandlerContext uiEventContext, AbstractUIEvent abstractSimpleDebuggerUIEvent) {
		SimpleDebuggerLogger.info("Intentionally ignored event: " + abstractSimpleDebuggerUIEvent);
		return false;
	}
}
