package com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto;

import java.util.Optional;

/**
 * Represents a breadcrumb entry in the navigation history of an Inspection
 * Seance.
 * <p>
 * Stores the navigation order, a description of the inspected element, its
 * object identifier, and an optional page number when the navigation step is
 * associated with a specific collection page.
 * </p>
 * <p>
 * The {@code holdsHead} flag indicates whether this entry represents the
 * current position in the navigation history.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class BreadCrumbDTO {
	private final int breadCrumbOrder;
	private final String description;
	private final long objectId;
	private final Optional<Integer> pageNumber;
	private final boolean holdsHead;

	/**
	 * Creates a breadcrumb entry with the specified navigation information.
	 *
	 * @param breadCrumbOrder the position of this entry in the navigation history
	 * @param description     the description displayed for this entry
	 * @param objectId        the identifier of the associated inspected object
	 * @param pageNumber      the collection page number, or {@code null} if the
	 *                        entry is not associated with a specific page
	 * @param holdsHead       {@code true} if this entry represents the current
	 *                        navigation position; {@code false} otherwise
	 */
	public BreadCrumbDTO(int breadCrumbOrder, String description, long objectId, Integer pageNumber,
			boolean holdsHead) {
		super();
		this.breadCrumbOrder = breadCrumbOrder;
		this.description = description;
		this.objectId = objectId;
		this.pageNumber = Optional.ofNullable(pageNumber);
		this.holdsHead = holdsHead;
	}

	public boolean doesHoldHead() {
		return holdsHead;
	}

	public int getBreadCrumbOrder() {
		return breadCrumbOrder;
	}

	public Optional<Integer> getPageNumber() {
		return pageNumber;
	}

	public String getDescription() {
		return description;
	}

	public long getObjectId() {
		return objectId;
	}
}