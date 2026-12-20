package com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.details;

/**
 * Represents detailed information about an element displayed in the debugger
 * user interface.
 * <p>
 * Stores the element name, its type or return type, and its textual value.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class UserElementDetailDTO {
	/**
	 * The name of the represented element.
	 */
	private final String name;
	/**
	 * The type of the represented element or its return type.
	 */
	private final String typeOrReturnType;
	/**
	 * The textual representation of the element's value.
	 */
	private final String value;

	/**
	 * Creates a DTO containing detailed information about an element.
	 *
	 * @param name             the element name
	 * @param typeOrReturnType the element type or return type
	 * @param value            the textual representation of the element's value
	 */
	public UserElementDetailDTO(String name, String typeOrReturnType, String value) {
		super();
		this.name = name;
		this.typeOrReturnType = typeOrReturnType;
		this.value = value;
	}

	/**
	 * Returns the element name.
	 *
	 * @return the element name
	 */
	public String getName() {
		return name;
	}

	/**
	 * Returns the element type or return type.
	 *
	 * @return the element type or return type
	 */
	public String getTypeOrReturnType() {
		return typeOrReturnType;
	}

	/**
	 * Returns the textual representation of the element's value.
	 *
	 * @return the textual value
	 */
	public String getValue() {
		return value;
	}
}