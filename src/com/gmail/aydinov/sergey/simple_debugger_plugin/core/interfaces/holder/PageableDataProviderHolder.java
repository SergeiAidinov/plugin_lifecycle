package com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.holder;

/**
 * Defines a holder for a pageable data provider, extending the common data
 * provider holder contract with an operation to stop the provider.
 * <p>
 * In addition to the operations inherited from {@link DataProviderHolder},
 * implementations provide a way to stop the execution associated with the
 * pageable data provider.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public interface PageableDataProviderHolder extends DataProviderHolder {
	/**
	 * Stops the pageable data provider and its associated execution mechanism.
	 */
	void stopDataProvider();
}