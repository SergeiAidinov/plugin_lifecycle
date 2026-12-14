package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;

/**
 * An empty implementation of {@link UIEventHandler} for UI events that do not
 * require a dedicated event handler.
 * <p>
 * Used when the event type alone is sufficient to identify the action to be
 * performed.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class EmptyHandler implements UIEventHandler {
	/**
	 * Does not perform any event-specific processing.
	 *
	 * @param uiEventContext the context associated with the UI event
	 * @param uIEvent        the UI event to be handled
	 * @return {@code false} in all cases
	 */
	@Override
	public boolean handle(HandlerContext uiEventContext, AbstractUIEvent uIEvent) {
		return false;
	}
}
