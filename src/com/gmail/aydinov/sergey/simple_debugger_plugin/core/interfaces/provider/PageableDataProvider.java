package com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider;

/**
 * Defines a data provider capable of retrieving data in pages.
 * <p>
 * Extends {@link DataProvider} with an operation for requesting a specific
 * page of data or requesting data without specifying a page number.
 * </p>
 * <p>
 * Implementations use this interface to support incremental retrieval of
 * data from the target application, avoiding the need to load an entire
 * collection at once.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public interface PageableDataProvider extends DataProvider {

	/**
	 * Processes a request for a page of data.
	 *
	 * @param pageNumber the requested page number, or {@code null} when no
	 *                   specific page is requested
	 */
	void handlePageRequest(Integer pageNumber);

}