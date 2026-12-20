package com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection;

import java.util.Optional;

import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;

/**
 * Represents a single step in the navigation history of an Inspection Seance.
 * <p>
 * Stores the breadcrumb order, the identifier of the inspected object, the UI
 * event associated with the navigation step, and its description. An optional
 * page number identifies the collection page associated with the step, when
 * applicable.
 * </p>
 * <p>
 * The stored UI event allows the corresponding navigation action to be
 * retrieved when the user selects this step in the breadcrumb history.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class NavigationHistoryStep {
	private final int breadCrumbOrder;
	private final long objectId;
	private final AbstractUIEvent abstractUIEvent;
	private final String description;
	private final Optional<Integer> pageNumber;

	/**
	 * Creates a navigation history step.
	 *
	 * @param breadCrumbOrder the position of the step in the breadcrumb history
	 * @param objectId        the identifier of the inspected object
	 * @param abstractUIEvent the UI event associated with the navigation step
	 * @param description     the description displayed in the breadcrumb
	 * @param pageNumber      the collection page number, or {@code null} if the
	 *                        step is not associated with a page
	 */
	public NavigationHistoryStep(int breadCrumbOrder, long objectId, AbstractUIEvent abstractUIEvent,
			String description, Integer pageNumber) {
		this.breadCrumbOrder = breadCrumbOrder;
		this.objectId = objectId;
		this.abstractUIEvent = abstractUIEvent;
		this.description = description;
		this.pageNumber = Optional.ofNullable(pageNumber);
	}

	public int getBreadCrumbOrder() {
		return breadCrumbOrder;
	}

	public long getObjectId() {
		return objectId;
	}

	public AbstractUIEvent getAbstractUIEvent() {
		return abstractUIEvent;
	}

	public String getDescription() {
		return description;
	}

	public Optional<Integer> getPageNumber() {
		return pageNumber;
	}
}