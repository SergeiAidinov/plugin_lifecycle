package com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.holder;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.DataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.AbstractSimpleDebuggerEvent;

/**
 * Defines a holder responsible for managing access to a data provider and
 * forwarding events to it.
 * <p>
 * Provides a common interface for handling events, starting data provider
 * execution, terminating the current request, and accessing the underlying data
 * provider.
 * </p>
 * <p>
 * The actual execution and lifecycle management behavior depends on the
 * implementing class.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public interface DataProviderHolder {
	/**
	 * Forwards an event to the data provider managed by this holder.
	 *
	 * @param abstractSimpleDebuggerEvent the event to handle
	 */
	void handleEvent(AbstractSimpleDebuggerEvent abstractSimpleDebuggerEvent);

	/**
	 * Starts the data provider or its associated execution mechanism.
	 */
	void startDataProvider();

	/**
	 * Terminates the currently executing data provider request, if supported by the
	 * implementation.
	 */
	void terminateCurrentRequest();

	/**
	 * Returns the data provider managed by this holder.
	 *
	 * @return the underlying data provider
	 */
	DataProvider getDataProvider();
}