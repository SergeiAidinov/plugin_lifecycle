package com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection;

import java.util.List;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation.Tag;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.BreadCrumbDTO;

/**
 * Base class for inspection DTOs representing individual pages of a collection.
 * <p>
 * Extends {@link AbstractInspectionDTO} with collection metadata and pagination
 * information, including the total number of elements, the current page index,
 * and the total number of pages.
 * </p>
 * <p>
 * Provides methods for determining whether a next or previous page is
 * available.
 * </p>
 *
 * @param <T> the type of elements represented by the concrete collection page
 *            DTO
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public abstract class AbstractInspectionCollectionPage<T> extends AbstractInspectionDTO {
	/**
	 * The total number of elements in the collection, represented as a string.
	 */
	private final String totalElements;
	/**
	 * The zero-based index of the current page.
	 */
	private final int currentPage;
	/**
	 * The total number of pages in the collection, represented as a string.
	 */
	private final String totalPages;
	/**
	 * The type of the inspected collection.
	 */
	private final String collectionType;

	/**
	 * Creates a collection page DTO with collection metadata and pagination
	 * information.
	 *
	 * @param tag            the tag identifying the inspected element
	 * @param elementName    the display name of the inspected element
	 * @param elementType    the type of the inspected element
	 * @param collectionType the type of the inspected collection
	 * @param totalElements  the total number of elements in the collection
	 * @param currentPage    the zero-based index of the current page
	 * @param totalPages     the total number of pages in the collection
	 * @param breadcrumbs    the breadcrumb path from the root element
	 * @param objectId       the identifier of the associated target object
	 */
	protected AbstractInspectionCollectionPage(Tag tag, String elementName, String elementType, String collectionType,
			String totalElements, int currentPage, String totalPages, List<PairDTO<Integer, BreadCrumbDTO>> breadcrumbs,
			Long objectId) {
		super(tag, elementName, elementType, breadcrumbs, objectId);
		this.collectionType = collectionType;
		this.totalElements = totalElements;
		this.currentPage = currentPage;
		this.totalPages = totalPages;
	}

	/**
	 * Returns the total number of elements in the collection.
	 *
	 * @return the total number of elements as a string
	 */
	public String getTotalElements() {
		return totalElements;
	}

	/**
	 * Returns the zero-based index of the current page.
	 *
	 * @return the current page index
	 */
	public int getCurrentPage() {
		return currentPage;
	}

	/**
	 * Returns the total number of pages in the collection.
	 *
	 * @return the total number of pages as a string
	 */
	public String getTotalPages() {
		return totalPages;
	}

	/**
	 * Returns the type of the inspected collection.
	 *
	 * @return the collection type
	 */
	public String getCollectionType() {
		return collectionType;
	}

	/**
	 * Determines whether another page follows the current page.
	 *
	 * @return {@code true} if the current page index is less than the last page
	 *         index; {@code false} otherwise
	 */
	public boolean hasNextPage() {
		return currentPage < Integer.valueOf(totalPages) - 1;
	}

	/**
	 * Determines whether a page precedes the current page.
	 *
	 * @return {@code true} if the current page index is greater than zero;
	 *         {@code false} otherwise
	 */
	public boolean hasPreviousPage() {
		return currentPage > 0;
	}
}