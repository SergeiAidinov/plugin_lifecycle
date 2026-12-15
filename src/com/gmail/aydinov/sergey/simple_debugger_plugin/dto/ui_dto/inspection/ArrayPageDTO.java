package com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection;

import java.util.List;
import java.util.Map;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation.Tag;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.BreadCrumbDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;

/**
 * Represents a page of an array or index-based collection inspected in the
 * debugger user interface.
 * <p>
 * Extends {@link AbstractInspectionCollectionPage} with the index range covered
 * by the page and a map of collection entries indexed by integers. Each entry
 * is represented internally by a {@link UniversalElementRepresentation}.
 * </p>
 * <p>
 * Instances are created using the {@link Builder} class.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class ArrayPageDTO extends AbstractInspectionCollectionPage<PairDTO<Integer, InnerElementRepresentationDTO>> {
	/**
	 * The starting index of the range represented by this page.
	 */
	private final int fromIndex;
	/**
	 * The ending index of the range represented by this page.
	 */
	private final int toIndex;
	/**
	 * Collection entries indexed by their integer indices.
	 */
	private final Map<Integer, UniversalElementRepresentation> entries;

	/**
	 * Creates an array page DTO using the values supplied by the builder.
	 *
	 * @param builder the builder containing the page data
	 */
	private ArrayPageDTO(Builder builder) {
		super(builder.anchorTag, builder.elementName, builder.elementType, builder.collectionType,
				builder.totalElements, builder.currentPage, builder.totalPages, builder.breadcrumbs, builder.objectId);
		this.fromIndex = builder.fromIndex;
		this.toIndex = builder.toIndex;
		this.entries = builder.entries;
	}

	/**
	 * Returns the starting index of the range represented by this page.
	 *
	 * @return the starting index
	 */
	public int getFromIndex() {
		return fromIndex;
	}

	/**
	 * Returns the ending index of the range represented by this page.
	 *
	 * @return the ending index
	 */
	public int getToIndex() {
		return toIndex;
	}

	/**
	 * Returns the collection entries indexed by their integer indices.
	 *
	 * @return the map of collection entries
	 */
	public Map<Integer, UniversalElementRepresentation> getEntries() {
		return entries;
	}

	/**
	 * Creates a new builder for constructing an {@link ArrayPageDTO}.
	 *
	 * @return a new builder instance
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Builds an {@link ArrayPageDTO} by collecting its metadata, pagination
	 * information, index range, and collection entries.
	 */
	public static class Builder {
		/**
		 * The identifier of the associated target object.
		 */
		public Long objectId;
		/**
		 * The display name of the inspected element.
		 */
		private String elementName;
		/**
		 * The type of the inspected element.
		 */
		private String elementType;
		/**
		 * The type of the inspected collection.
		 */
		private String collectionType;
		/**
		 * The total number of elements in the collection, represented as a string.
		 */
		private String totalElements;
		/**
		 * The zero-based index of the current page.
		 */
		private int currentPage;
		/**
		 * The total number of pages in the collection, represented as a string.
		 */
		private String totalPages;
		/**
		 * The starting index of the range represented by this page.
		 */
		private int fromIndex;
		/**
		 * The ending index of the range represented by this page.
		 */
		private int toIndex;
		/**
		 * The collection entries indexed by their integer indices.
		 */
		private Map<Integer, UniversalElementRepresentation> entries;
		/**
		 * The tag identifying the inspected element.
		 */
		private Tag anchorTag;
		/**
		 * The breadcrumb path used for navigation in the debugger user interface.
		 */
		private List<PairDTO<Integer, BreadCrumbDTO>> breadcrumbs;

		/**
		 * Sets the display name of the inspected element.
		 *
		 * @param name the element name
		 * @return this builder
		 */
		public Builder elementName(String name) {
			this.elementName = name;
			return this;
		}

		/**
		 * Sets the type of the inspected element.
		 *
		 * @param type the element type
		 * @return this builder
		 */
		public Builder elementType(String type) {
			this.elementType = type;
			return this;
		}

		/**
		 * Sets the type of the inspected collection.
		 *
		 * @param type the collection type
		 * @return this builder
		 */
		public Builder collectionType(String type) {
			this.collectionType = type;
			return this;
		}

		/**
		 * Sets the total number of elements in the collection.
		 *
		 * @param total the total number of elements as a string
		 * @return this builder
		 */
		public Builder totalElements(String total) {
			this.totalElements = total;
			return this;
		}

		/**
		 * Sets the zero-based index of the current page.
		 *
		 * @param page the current page index
		 * @return this builder
		 */
		public Builder currentPage(int page) {
			this.currentPage = page;
			return this;
		}

		/**
		 * Sets the total number of pages in the collection.
		 *
		 * @param pages the total number of pages as a string
		 * @return this builder
		 */
		public Builder totalPages(String pages) {
			this.totalPages = pages;
			return this;
		}

		/**
		 * Sets the starting index of the range represented by this page.
		 *
		 * @param from the starting index
		 * @return this builder
		 */
		public Builder fromIndex(int from) {
			this.fromIndex = from;
			return this;
		}

		/**
		 * Sets the ending index of the range represented by this page.
		 *
		 * @param to the ending index
		 * @return this builder
		 */
		public Builder toIndex(int to) {
			this.toIndex = to;
			return this;
		}

		/**
		 * Sets the collection entries indexed by their integer indices.
		 *
		 * @param collectionElements the map of collection entries
		 * @return this builder
		 */
		public Builder entries(Map<Integer, UniversalElementRepresentation> collectionElements) {
			this.entries = collectionElements;
			return this;
		}

		/**
		 * Sets the tag identifying the inspected element.
		 *
		 * @param tag the element tag
		 * @return this builder
		 */
		public Builder anchorTag(Tag tag) {
			this.anchorTag = tag;
			return this;
		}

		/**
		 * Sets the breadcrumb path used for navigation.
		 *
		 * @param breadcrumbs the breadcrumb path
		 * @return this builder
		 */
		public Builder breadcrumbs(List<PairDTO<Integer, BreadCrumbDTO>> breadcrumbs) {
			this.breadcrumbs = breadcrumbs;
			return this;
		}

		/**
		 * Sets the identifier of the associated target object.
		 *
		 * @param objectId the target object identifier
		 * @return this builder
		 */
		public Builder objectId(Long objectId) {
			this.objectId = objectId;
			return this;
		}

		/**
		 * Builds an {@link ArrayPageDTO} using the values currently stored in this
		 * builder.
		 *
		 * @return the constructed array page DTO
		 */
		public ArrayPageDTO build() {
			return new ArrayPageDTO(this);
		}
	}
}