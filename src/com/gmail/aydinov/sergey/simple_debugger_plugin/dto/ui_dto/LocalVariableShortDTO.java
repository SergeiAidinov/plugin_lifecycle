package com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.ValueCategory;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.TripletDTO;
import com.sun.jdi.ObjectReference;

/**
 * Represents a local variable using a compact set of information required by
 * the debugger user interface.
 * <p>
 * Stores the variable's name, additional information, displayed value, value
 * category, and declared type or return type. It also provides collection type
 * information and retains the associated JDI object reference when available.
 * </p>
 * <p>
 * The stored {@link ObjectReference} provides access to the corresponding
 * object in the target application through JDI.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class LocalVariableShortDTO {
	private final String elementName;
	private final String additionalInfo;
	private final String value;
	private final ValueCategory valueCategory;
	private final String typeOrReturnType;
	private final TripletDTO<String, String, String> data;
	private final ObjectReference objectReference;

	/**
	 * Creates a compact representation of a local variable.
	 *
	 * @param elementName      the name of the variable
	 * @param additionalInfo   additional information associated with the variable
	 * @param value            the displayed value of the variable
	 * @param valueCategory    the category of the represented value
	 * @param typeOrReturnType the declared type or return type associated with the
	 *                         variable
	 * @param data             collection type information and its generic type
	 *                         parameters, or {@code null} when this information is
	 *                         not available
	 * @param objectReference  the JDI reference to the corresponding object in the
	 *                         target application, or {@code null} if no object
	 *                         reference is available
	 */
	public LocalVariableShortDTO(String elementName, String additionalInfo, String value, ValueCategory valueCategory,
			String typeOrReturnType, TripletDTO<String, String, String> data, ObjectReference objectReference) {
		this.elementName = elementName;
		this.additionalInfo = additionalInfo;
		this.value = value;
		this.valueCategory = valueCategory;
		this.typeOrReturnType = typeOrReturnType;
		this.data = data;
		this.objectReference = objectReference;
	}

	public String getElementName() {
		return elementName;
	}

	public String getAdditionalInfo() {
		return additionalInfo;
	}

	public String getValue() {
		return value;
	}

	public ValueCategory getValueCategory() {
		return valueCategory;
	}

	public String getTypeOrReturnType() {
		return typeOrReturnType;
	}

	public TripletDTO<String, String, String> getData() {
		return data;
	}

	public ObjectReference getObjectReference() {
		return objectReference;
	}
}