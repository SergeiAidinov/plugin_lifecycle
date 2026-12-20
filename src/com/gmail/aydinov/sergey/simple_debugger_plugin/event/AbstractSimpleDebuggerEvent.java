package com.gmail.aydinov.sergey.simple_debugger_plugin.event;

/**
 * Base class for all events in the Simple Debugger Plugin.
 * <p>
 * Stores the event type shared by all concrete debugger event classes.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aydinov/">
 *         https://www.linkedin.com/in/sergei-aydinov/</a>
 * @since 1.0
 */
public abstract class AbstractSimpleDebuggerEvent {
	private final SimpleDebuggerEventTypes.SimpleDebuggerEventType type;

	/**
	 * Constructs an event with the specified event type.
	 *
	 * @param type the type of this event
	 */
	protected AbstractSimpleDebuggerEvent(SimpleDebuggerEventTypes.SimpleDebuggerEventType type) {
		this.type = type;
	}

	/**
	 * Returns the type of this event.
	 *
	 * @return the event type
	 */
	public SimpleDebuggerEventTypes.SimpleDebuggerEventType getType() {
		return type;
	}
}