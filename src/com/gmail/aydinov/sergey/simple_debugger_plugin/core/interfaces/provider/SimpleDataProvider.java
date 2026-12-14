package com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider;

import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;

/**
 * Defines a data provider responsible for retrieving information about
 * individual elements of the target application.
 * <p>
 * Extends {@link DataProvider} with an operation for processing requests
 * represented by {@link InnerElementRepresentationDTO} objects. These requests
 * identify elements whose information is required for further inspection.
 * </p>
 * <p>
 * Unlike {@link PageableDataProvider}, which handles requests for pages of
 * data, implementations of this interface process requests for individual
 * elements.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public interface SimpleDataProvider extends DataProvider {
	/**
	 * Processes a request to retrieve information about the specified element.
	 *
	 * @param innerElementRepresentationDTO the representation of the element to be
	 *                                      inspected
	 */
	void handleElementRequest(InnerElementRepresentationDTO innerElementRepresentationDTO);
}