package com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto;

import java.util.List;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.ValueCategory;

/**
 * Represents either the key or the value of a map entry in a form suitable for
 * the debugger user interface.
 * <p>
 * Stores the textual representation of the represented key or value, its target
 * object identifier, value category, type name, and subordinate elements when
 * available.
 * </p>
 * <p>
 * The {@code elementName} field is used to associate a value representation
 * with its corresponding map key. It is {@code null} when this DTO represents
 * the key itself.
 * </p>
 * <p>
 * The {@code elements} field contains subordinate representations of the
 * associated object, allowing its internal structure to be inspected.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class MapEntryDTO {
	private final String elementName;
	private final String value;
	private final long objectId;
	private final ValueCategory valueCategory;
	private final List<InnerElementRepresentationDTO> elements;
	private final String typeName;

	/**
	 * Creates a representation of either a map key or its corresponding value.
	 *
	 * @param elementName   the textual representation of the corresponding map key
	 *                      when representing a value, or {@code null} when
	 *                      representing the key itself
	 * @param value         the textual representation of the represented key or
	 *                      value
	 * @param objectId      the unique identifier of the associated target object,
	 *                      or {@code -1} if the represented key or value is
	 *                      {@code null}
	 * @param valueCategory the category of the represented key or value
	 * @param elements      subordinate elements of the associated target object, or
	 *                      an empty list if no subordinate elements are available
	 * @param typeName      the fully qualified type name of the represented object,
	 *                      or {@code null} if the represented key or value is
	 *                      {@code null}
	 */
	public MapEntryDTO(String elementName, String value, long objectId, ValueCategory valueCategory,
			List<InnerElementRepresentationDTO> elements, String typeName) {
		this.elementName = elementName;
		this.value = value;
		this.objectId = objectId;
		this.valueCategory = valueCategory;
		this.elements = elements;
		this.typeName = typeName;
	}

	public String getElementName() {
		return elementName;
	}

	public String getValue() {
		return value;
	}

	public long getObjectId() {
		return objectId;
	}

	public ValueCategory getValueCategory() {
		return valueCategory;
	}

	public List<InnerElementRepresentationDTO> getElements() {
		return elements;
	}

	public String getTypeName() {
		return typeName;
	}
}