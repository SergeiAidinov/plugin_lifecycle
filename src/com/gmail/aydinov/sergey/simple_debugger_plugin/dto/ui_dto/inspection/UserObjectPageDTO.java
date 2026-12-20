package com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection;

import java.util.List;
import java.util.Objects;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation.Tag;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.BreadCrumbDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;

/**
 * Represents a page containing the elements of an inspected user object in the
 * debugger user interface.
 * <p>
 * Extends {@link AbstractInspectionDTO} with the class type of the inspected
 * object and a list of its represented elements.
 * </p>
 * <p>
 * Equality and hash code are based exclusively on the {@code classType} and
 * {@code entries} fields declared in this class. Inherited fields are not
 * included in these operations.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class UserObjectPageDTO extends AbstractInspectionDTO {
	/**
	 * The class type of the inspected user object.
	 */
	private final String classType;
	/**
	 * The elements belonging to the inspected user object.
	 */
	private List<InnerElementRepresentationDTO> entries;

	/**
	 * Creates a user object page DTO using the values supplied by the builder.
	 *
	 * @param builder the builder containing the page data
	 */
	private UserObjectPageDTO(Builder builder) {
		super(builder.anchorTag, builder.elementName, builder.elementType, builder.breadcrumbs, builder.objectId);
		this.classType = builder.classType;
		this.entries = builder.entries;
	}

	/**
	 * Returns the class type of the inspected user object.
	 *
	 * @return the class type
	 */
	public String getClassType() {
		return classType;
	}

	/**
	 * Returns the elements belonging to the inspected user object.
	 *
	 * @return the list of represented elements
	 */
	public List<InnerElementRepresentationDTO> getEntries() {
		return entries;
	}

	/**
	 * Returns a string representation of this DTO, including its class type and
	 * entries.
	 *
	 * @return the string representation
	 */
	@Override
	public String toString() {
		return "UserObjectPageDTO [classType=" + classType + ", entries=" + entries + "]";
	}

	/**
	 * Computes the hash code using the {@code classType} and {@code entries} fields
	 * declared in this class.
	 *
	 * @return the hash code
	 */
	@Override
	public int hashCode() {
		return Objects.hash(classType, entries);
	}

	/**
	 * Compares this DTO with another object for equality. Two instances are
	 * considered equal if their {@code classType} and {@code entries} fields are
	 * equal.
	 *
	 * @param obj the object to compare with
	 * @return {@code true} if the specified object is equal to this DTO;
	 *         {@code false} otherwise
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		UserObjectPageDTO other = (UserObjectPageDTO) obj;
		return Objects.equals(classType, other.classType) && Objects.equals(entries, other.entries);
	}

	/**
	 * Creates a new builder for constructing a {@link UserObjectPageDTO}.
	 *
	 * @return a new builder instance
	 */
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Builds a {@link UserObjectPageDTO} by collecting the object metadata, class
	 * type, breadcrumb path, and represented elements.
	 */
	public static class Builder {
		/**
		 * The identifier of the associated target object.
		 */
		private Long objectId;
		/**
		 * The display name of the inspected element.
		 */
		private String elementName;
		/**
		 * The type of the inspected element.
		 */
		private String elementType;
		/**
		 * The class type of the inspected user object.
		 */
		private String classType;
		/**
		 * The elements belonging to the inspected user object.
		 */
		private List<InnerElementRepresentationDTO> entries;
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
		 * Sets the class type of the inspected user object.
		 *
		 * @param classType the class type
		 * @return this builder
		 */
		public Builder classType(String classType) {
			this.classType = classType;
			return this;
		}

		/**
		 * Sets the elements belonging to the inspected user object.
		 *
		 * @param fields the list of represented elements
		 * @return this builder
		 */
		public Builder entries(List<InnerElementRepresentationDTO> fields) {
			this.entries = fields;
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
		 * Builds a {@link UserObjectPageDTO} using the values currently stored in this
		 * builder.
		 *
		 * @return the constructed user object page DTO
		 */
		public UserObjectPageDTO build() {
			return new UserObjectPageDTO(this);
		}
	}
}