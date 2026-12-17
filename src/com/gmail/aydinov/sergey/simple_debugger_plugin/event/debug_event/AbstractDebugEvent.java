package com.gmail.aydinov.sergey.simple_debugger_plugin.event.debug_event;

import com.gmail.aydinov.sergey.simple_debugger_plugin.event.AbstractSimpleDebuggerEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes;

/**
 * Base class for all events emitted by the simple debugger.
 * <p>
 * Author: Sergei Aidinov <br>
 * Email: <a href="mailto:sergey.aydinov@gmail.com">sergey.aydinov@gmail.com</a>
 * </p>
 *
 * @since 1.0
 */
public class AbstractDebugEvent extends AbstractSimpleDebuggerEvent {
	/**
	 * Creates a debug event with the specified event type.
	 *
	 * @param type the type of the debug event
	 */
	public AbstractDebugEvent(SimpleDebuggerEventTypes.SimpleDebuggerEventType type) {
		super(type);
	}
}