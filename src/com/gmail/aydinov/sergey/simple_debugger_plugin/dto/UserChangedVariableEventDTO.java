package com.gmail.aydinov.sergey.simple_debugger_plugin.dto;

/**
 * Represents a user-requested change to the value of a local variable.
 * <p>
 * Stores the variable name, its type for informational purposes, and the new
 * value assigned by the user.
 * </p>
 * <p>
 * Unlike {@link UserChangedFieldEventDTO}, the new value is stored as an
 * {@link Object} without conversion to a string representation.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public class UserChangedVariableEventDTO {
	private final String name; // the variable name
	private final String type; // the variable type (informational)
	private final Object newValue; // the new value assigned by the user

	/**
	 * Creates an event describing a requested change to a local variable.
	 *
	 * @param name     the name of the variable
	 * @param type     the variable type, provided for informational purposes
	 * @param newValue the new value assigned to the variable
	 */
	public UserChangedVariableEventDTO(String name, String type, Object newValue) {
		this.name = name;
		this.type = type;
		this.newValue = newValue;
	}

	public String getName() {
		return name;
	}

	public String getType() {
		return type;
	}

	public Object getNewValue() {
		return newValue;
	}
}