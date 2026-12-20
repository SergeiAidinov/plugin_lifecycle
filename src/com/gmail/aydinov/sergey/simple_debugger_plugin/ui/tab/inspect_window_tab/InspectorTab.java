package com.gmail.aydinov.sergey.simple_debugger_plugin.ui.tab.inspect_window_tab;

import org.eclipse.swt.widgets.Composite;

import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.details.UserInstanceDetailsDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection.AbstractInspectionDTO;

/**
 * Defines the common contract for tabs displayed in the object inspection
 * window.
 * <p>
 * Implementations provide an SWT control for displaying inspection data, update
 * their contents when an inspection page is received, and display additional
 * object information supplied by the backend.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public interface InspectorTab {
	/**
	 * Returns the SWT control associated with this inspector tab.
	 *
	 * @return the root composite of this tab
	 */
	Composite getControl();

	/**
	 * Displays the supplied inspection page.
	 *
	 * @param page the inspection page containing the data to display
	 */
	void showPage(AbstractInspectionDTO page);

	/**
	 * Displays additional information about an object received from the backend.
	 *
	 * @param userInstanceDetailsDTO the DTO containing the object's detailed
	 *                               information
	 */
	void showFieldInfoPopupFromBackend(UserInstanceDetailsDTO userInstanceDetailsDTO);
}
