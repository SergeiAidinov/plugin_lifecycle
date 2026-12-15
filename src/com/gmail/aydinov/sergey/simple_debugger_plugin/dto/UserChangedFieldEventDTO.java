package com.gmail.aydinov.sergey.simple_debugger_plugin.dto;

import java.util.Objects;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation.Tag;

/**
 * Represents an event describing a user-requested change to a field value.
 * <p>
 * Stores the tag identifying the field and the new value supplied by the user.
 * The new value is converted to its string representation when this object is
 * created. If the supplied value is {@code null}, the stored value is also
 * {@code null}.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public class UserChangedFieldEventDTO {
	private final Tag tag;
	private final String newValue;

	/**
	 * Creates an event describing a requested field value change.
	 *
	 * @param tag      the tag identifying the field to be changed
	 * @param newValue the new field value; converted to a string, or {@code null}
	 *                 if no value is supplied
	 */
	public UserChangedFieldEventDTO(Tag tag, Object newValue) {
		this.tag = tag;
		this.newValue = Objects.nonNull(newValue) ? newValue.toString() : null;
	}

	public Tag getTag() {
		return tag;
	}

	public String getNewValue() {
		return newValue;
	}

	/**
	 * Returns a string representation of this event, including the field tag and
	 * the new value.
	 *
	 * @return a string representation of this event
	 */
	@Override
	public String toString() {
		return "UserChangedFieldEventDTO [tag=" + tag + ", newValue=" + newValue + "]";
	}
}