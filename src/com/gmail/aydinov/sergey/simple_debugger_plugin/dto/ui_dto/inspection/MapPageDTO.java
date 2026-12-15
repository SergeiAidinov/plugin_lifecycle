package com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection;

import java.util.List;
import java.util.Map;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation.Tag;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.BreadCrumbDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.MapEntryDTO;

/**
 * Represents a page of a map inspected in the debugger user interface.
 * <p>
 * Extends {@link AbstractInspectionCollectionPage} with the index range covered
 * by the page, a representation of the inspected map, and a map of entries
 * represented as key-value pairs of {@link MapEntryDTO} instances.
 * </p>
 * <p>
 * Instances are created using the {@link Builder} class.
 * </p>
 *
 * @param <K> the generic key type associated with the inspected map
 * @param <V> the generic value type associated with the inspected map
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class MapPageDTO<K, V> extends AbstractInspectionCollectionPage<PairDTO<K, V>> {
	/**
	 * The starting index of the range represented by this page.
	 */
	private final int fromIndex;
	/**
	 * The ending index of the range represented by this page.
	 */
	private final int toIndex;
	/**
	 * The UI representation of the inspected map itself.
	 */
	private final InnerElementRepresentationDTO anchorMap;
	/**
	 * The map entries included in this page. Each key represents a map key, and its
	 * associated value represents the corresponding map value.
	 */
	private final Map<MapEntryDTO, MapEntryDTO> entries;

	/**
	 * Creates a map page DTO using the values supplied by the builder.
	 *
	 * @param builder the builder containing the page data
	 */
	private MapPageDTO(Builder<K, V> builder) {
		super(builder.anchorTag, builder.elementName, builder.elementType, builder.collectionType, builder.totalEntries,
				builder.currentPage, builder.totalPages, builder.breadcrumbs, builder.objectId);
		this.fromIndex = builder.fromIndex;
		this.toIndex = builder.toIndex;
		this.entries = builder.entries;
		this.anchorMap = builder.anchorMap;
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
	 * Returns the map entries included in this page.
	 *
	 * @return a map associating key representations with their corresponding value
	 *         representations
	 */
	public Map<MapEntryDTO, MapEntryDTO> getEntries() {
		return entries;
	}

	/**
	 * Returns the UI representation of the inspected map itself.
	 *
	 * @return the representation of the inspected map
	 */
	public InnerElementRepresentationDTO getAnchorMap() {
		return anchorMap;
	}

	/**
	 * Creates a new builder for constructing a {@link MapPageDTO}.
	 *
	 * @param <K> the generic key type
	 * @param <V> the generic value type
	 * @return a new builder instance
	 */
	public static <K, V> Builder<K, V> builder() {
		return new Builder<>();
	}

	/**
	 * Builds a {@link MapPageDTO} by collecting its metadata, pagination
	 * information, index range, map representation, and entries.
	 *
	 * @param <K> the generic key type
	 * @param <V> the generic value type
	 */
	public static class Builder<K, V> {
		/**
		 * The UI representation of the inspected map itself.
		 */
		public InnerElementRepresentationDTO anchorMap;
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
		 * The total number of entries in the collection, represented as a string.
		 */
		private String totalEntries;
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
		 * The map entries included in this page.
		 */
		private Map<MapEntryDTO, MapEntryDTO> entries;
		/**
		 * The tag identifying the inspected element.
		 */
		private Tag anchorTag;
		/**
		 * The breadcrumb path used for navigation. Initially contains no breadcrumb
		 * items.
		 */
		private List<PairDTO<Integer, BreadCrumbDTO>> breadcrumbs = List.of();

		/**
		 * Sets the UI representation of the inspected map.
		 *
		 * @param anchorMap the map representation
		 * @return this builder
		 */
		public Builder<K, V> anchorMap(InnerElementRepresentationDTO anchorMap) {
			this.anchorMap = anchorMap;
			return this;
		}

		/**
		 * Sets the display name of the inspected element.
		 *
		 * @param name the element name
		 * @return this builder
		 */
		public Builder<K, V> elementName(String name) {
			this.elementName = name;
			return this;
		}

		/**
		 * Sets the type of the inspected element.
		 *
		 * @param type the element type
		 * @return this builder
		 */
		public Builder<K, V> elementType(String type) {
			this.elementType = type;
			return this;
		}

		/**
		 * Sets the type of the inspected collection.
		 *
		 * @param type the collection type
		 * @return this builder
		 */
		public Builder<K, V> collectionType(String type) {
			this.collectionType = type;
			return this;
		}

		/**
		 * Sets the total number of entries in the collection.
		 *
		 * @param total the total number of entries as a string
		 * @return this builder
		 */
		public Builder<K, V> totalEntries(String total) {
			this.totalEntries = total;
			return this;
		}

		/**
		 * Sets the zero-based index of the current page.
		 *
		 * @param page the current page index
		 * @return this builder
		 */
		public Builder<K, V> currentPage(int page) {
			this.currentPage = page;
			return this;
		}

		/**
		 * Sets the total number of pages in the collection.
		 *
		 * @param pages the total number of pages as a string
		 * @return this builder
		 */
		public Builder<K, V> totalPages(String pages) {
			this.totalPages = pages;
			return this;
		}

		/**
		 * Sets the starting index of the range represented by this page.
		 *
		 * @param from the starting index
		 * @return this builder
		 */
		public Builder<K, V> fromIndex(int from) {
			this.fromIndex = from;
			return this;
		}

		/**
		 * Sets the ending index of the range represented by this page.
		 *
		 * @param to the ending index
		 * @return this builder
		 */
		public Builder<K, V> toIndex(int to) {
			this.toIndex = to;
			return this;
		}

		/**
		 * Sets the map entries included in this page.
		 *
		 * @param collectionElements the map associating key representations with their
		 *                           corresponding value representations
		 * @return this builder
		 */
		public Builder<K, V> entries(Map<MapEntryDTO, MapEntryDTO> collectionElements) {
			this.entries = collectionElements;
			return this;
		}

		/**
		 * Sets the tag identifying the inspected element.
		 *
		 * @param tag the element tag
		 * @return this builder
		 */
		public Builder<K, V> anchorTag(Tag tag) {
			this.anchorTag = tag;
			return this;
		}

		/**
		 * Sets the breadcrumb path used for navigation.
		 *
		 * @param breadcrumbs the breadcrumb path
		 * @return this builder
		 */
		public Builder<K, V> breadcrumbs(List<PairDTO<Integer, BreadCrumbDTO>> breadcrumbs) {
			this.breadcrumbs = breadcrumbs;
			return this;
		}

		/**
		 * Sets the identifier of the associated target object.
		 *
		 * @param objectId the target object identifier
		 * @return this builder
		 */
		public Builder<K, V> objectId(Long objectId) {
			this.objectId = objectId;
			return this;
		}

		/**
		 * Builds a {@link MapPageDTO} using the values currently stored in this
		 * builder.
		 *
		 * @return the constructed map page DTO
		 */
		public MapPageDTO<K, V> build() {
			return new MapPageDTO<>(this);
		}
	}
}