package com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.details;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation.Tag;

/**
 * Stores detailed information about a user object instance for presentation in
 * the debugger user interface.
 * <p>
 * Contains the tag identifying the represented element, its field name, type
 * name, object identifier, and inner elements grouped by integer keys. Each
 * group contains a list of {@link UserElementDetailDTO} instances.
 * </p>
 * <p>
 * Equality and hash code are based on all fields of this DTO.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class UserInstanceDetailsDTO {
	/**
	 * Identifies the represented element.
	 */
	private final Tag tag;
	/**
	 * The name of the field associated with the represented instance.
	 */
	private final String fieldName;
	/**
	 * The type name of the represented instance.
	 */
	private final String typeName;
	/**
	 * Inner elements organized into groups. Each group is identified by an integer
	 * key and contains a list of element details.
	 */
	private final Map<Integer, ArrayList<UserElementDetailDTO>> innerElementsByGroups;
	/**
	 * The unique identifier of the represented target object.
	 */
	private final Long objectId;

	/**
	 * Creates a DTO containing detailed information about a user object instance.
	 *
	 * @param tag                   the tag identifying the represented element
	 * @param fieldName             the name of the associated field
	 * @param typeName              the type name of the represented instance
	 * @param innerElementsByGroups inner elements organized into groups
	 * @param objectId              the unique identifier of the represented target
	 *                              object
	 */
	public UserInstanceDetailsDTO(Tag tag, String fieldName, String typeName,
			Map<Integer, ArrayList<UserElementDetailDTO>> innerElementsByGroups, Long objectId) {
		this.tag = tag;
		this.fieldName = fieldName;
		this.typeName = typeName;
		this.innerElementsByGroups = innerElementsByGroups;
		this.objectId = objectId;
	}

	/**
	 * Returns the tag identifying the represented element.
	 *
	 * @return the element tag
	 */
	public Tag getTag() {
		return tag;
	}

	/**
	 * Returns the name of the field associated with the represented instance.
	 *
	 * @return the field name
	 */
	public String getFieldName() {
		return fieldName;
	}

	/**
	 * Returns the type name of the represented instance.
	 *
	 * @return the type name
	 */
	public String getTypeName() {
		return typeName;
	}

	/**
	 * Returns the inner elements organized into groups.
	 *
	 * @return a map associating integer group identifiers with lists of element
	 *         details
	 */
	public Map<Integer, ArrayList<UserElementDetailDTO>> getInnerElementsByGroups() {
		return innerElementsByGroups;
	}

	/**
	 * Returns the unique identifier of the represented target object.
	 *
	 * @return the object identifier
	 */
	public Long getObjectId() {
		return objectId;
	}

	/**
	 * Computes the hash code using all fields of this DTO.
	 *
	 * @return the hash code
	 */
	@Override
	public int hashCode() {
		return Objects.hash(fieldName, innerElementsByGroups, objectId, tag, typeName);
	}

	/**
	 * Compares this DTO with another object for equality. Two instances are
	 * considered equal if they have the same values for all fields.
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
		UserInstanceDetailsDTO other = (UserInstanceDetailsDTO) obj;
		return Objects.equals(fieldName, other.fieldName)
				&& Objects.equals(innerElementsByGroups, other.innerElementsByGroups)
				&& Objects.equals(objectId, other.objectId) && Objects.equals(tag, other.tag)
				&& Objects.equals(typeName, other.typeName);
	}
}