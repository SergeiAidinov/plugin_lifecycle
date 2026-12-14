package com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider;

/**
 * Defines a pageable data provider whose current request can be terminated.
 * <p>
 * Extends {@link PageableDataProvider} with an operation for terminating an
 * ongoing data retrieval request. This allows the debugger to interrupt data
 * loading when the result is no longer needed, for example, when an Inspection
 * Seance is closed or a data provider is stopped.
 * </p>
 * <p>
 * Implementations are responsible for handling request termination and
 * releasing any resources associated with the interrupted operation.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public interface TerminableDataProvider extends PageableDataProvider {
	/**
	 * Terminates the currently executing data retrieval request.
	 */
	void terminateCurrentRequest();
}