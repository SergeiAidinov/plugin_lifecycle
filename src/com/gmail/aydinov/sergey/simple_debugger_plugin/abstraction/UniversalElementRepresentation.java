package com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction;

import java.util.UUID;

import com.gmail.aydinov.sergey.simple_debugger_plugin.utils.DebugUtils;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;

/**
 * Represents an element of the target application and stores information about
 * its runtime representation, type, value, and position in the element
 * hierarchy.
 * <p>
 * A universal element representation can describe different kinds of
 * application elements, including classes, interfaces, fields, methods, method
 * parameters, local variables, collection elements, and map elements.
 * </p>
 * <p>
 * The representation contains metadata such as the element name, type, value
 * category, current role, static modifier, and associated JDI references. It
 * also maintains an identifier for the represented object and its position in
 * the hierarchy through the inherited {@link Tag}.
 * </p>
 * <p>
 * Instances are created using the {@link Builder} or the provided factory
 * methods.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class UniversalElementRepresentation extends AbstractElementRepresentation
		implements Comparable<UniversalElementRepresentation> {
	/**
	 * Defines the kinds of elements that can be represented by a
	 * {@link UniversalElementRepresentation}.
	 */
	public enum UniversalElementType {
		INTERFACE, CLASS, ENUM, FIELD, METHOD, METHOD_PARAMETER, LOCAL_VARIABLE, UNKNOWN,
		/**
		 * Represents a reference to another element.
		 * <p>
		 * Retained from an abandoned architectural approach in version 2.0. Currently
		 * unused.
		 * </p>
		 */
		REFERENCE, COLLECTION_ELEMENT, MAP_ELEMENT, CACHED
	}

	/**
	 * Defines the role of an element within the current representation hierarchy.
	 */
	public enum CurrentRole {
		/**
		 * Represents a top-level class or interface included in the target application
		 * snapshot.
		 */
		OUTER,
		/**
		 * Represents an element nested within another element in the target application
		 * representation.
		 */
		INNER,
		/**
		 * Represents a local variable in the current execution context.
		 */
		LOCAL
	}

	/**
	 * Describes the category of a value held by a target application element.
	 */
	public enum ValueCategory {
		/**
		 * A value of a Java primitive type.
		 */
		PRIMITIVE,
		/**
		 * An instance of one of the standard Java wrapper classes: {@link Integer},
		 * {@link Long}, {@link Double}, {@link Float}, {@link Boolean},
		 * {@link Character}, {@link Byte}, or {@link Short}.
		 */
		WRAPPER,
		/**
		 * An instance of {@link String}.
		 */
		STRING,
		/**
		 * An object implementing {@link java.util.Collection}.
		 */
		COLLECTION,
		/**
		 * An array.
		 */
		ARRAY,
		/**
		 * An object implementing {@link java.util.Map}.
		 */
		MAP,
		/**
		 * An object that does not belong to any of the other recognized value
		 * categories.
		 */
		USER_OBJECT,
		/**
		 * A null value.
		 */
		NULL,
		/**
		 * A value whose category has not been specified.
		 */
		NOT_SPECIFIED,
		/**
		 * Represents an auxiliary element rather than an ordinary application value.
		 * <p>
		 * Retained from an abandoned architectural approach in version 2.0. Currently
		 * unused.
		 * </p>
		 */
		AUXILIARY,
		/**
		 * A value whose category could not be determined.
		 */
		UNKNOWN
	}

	private final ReferenceType referenceType;
	private final String elementName;
	private final String additionalInfo;
	private final UniversalElementType elementType;
	private CurrentRole currentRole;
	private final String value;
	private final boolean isStatic;
	private final ValueCategory valueCategory;
	private final String typeOrReturnType;
	private final Long objectId;
	// New field
	private final Long objectReferenceId;

	private UniversalElementRepresentation(Tag tag, ReferenceType referenceType, ObjectReference objectReference,
			String elementName, String additionalInfo, UniversalElementType elementType, CurrentRole currentRole,
			String value, boolean isStatic, ValueCategory valueCategory, String typeOrReturnType, int level,
			Long objectId) {
		super(tag, objectReference, level);
		this.referenceType = referenceType;
		this.elementName = elementName;
		this.additionalInfo = additionalInfo;
		this.elementType = elementType;
		this.currentRole = currentRole;
		this.value = value;
		this.isStatic = isStatic;
		this.valueCategory = valueCategory;
		this.typeOrReturnType = typeOrReturnType;
		this.objectId = objectId;
		// Compute the ID only once
		this.objectReferenceId = objectReference != null ? objectReference.uniqueID() : null;
	}

	// ===================== Getters =====================
	public ReferenceType getReferenceType() {
		return referenceType;
	}

	public String getElementName() {
		return elementName;
	}

	public UniversalElementType getElementType() {
		return elementType;
	}

	public CurrentRole getCurrentRole() {
		return currentRole;
	}

	public void setCurrentRole(CurrentRole currentRole) {
		this.currentRole = currentRole;
	}

	public String getAdditionalInfo() {
		return additionalInfo;
	}

	public String getValue() {
		return value;
	}

	public boolean isStatic() {
		return isStatic;
	}

	public ValueCategory getValueCategory() {
		return valueCategory;
	}

	public String getTypeOrReturnType() {
		return typeOrReturnType;
	}

	public int getLevel() {
		return super.getLevel();
	}

	public Long objectId() {
		return objectId;
	}

	public Long getObjectReferenceId() {
		return objectReferenceId;
	}

	/**
	 * Compares this element with another element.
	 * <p>
	 * Elements are ordered first by their {@link UniversalElementType} ordinal
	 * values and then alphabetically by their names, ignoring case.
	 * </p>
	 *
	 * @param other the element to compare with
	 * @return a negative integer, zero, or a positive integer as this element is
	 *         less than, equal to, or greater than the specified element
	 */
	@Override
	public int compareTo(UniversalElementRepresentation other) {
		if (other == null)
			return 1;
		int cmp = Integer.compare(this.elementType.ordinal(), other.elementType.ordinal());
		if (cmp != 0)
			return cmp;
		return this.elementName.compareToIgnoreCase(other.elementName);
	}

	@Override
	public String toString() {
		String indent = "  ".repeat(Math.max(0, getLevel()));
		return new StringBuilder().append(indent).append("UniversalElementRepresentation {").append("\n").append(indent)
				.append("  tag=").append(getTag()).append("\n").append(indent).append("  elementName=")
				.append(elementName).append("\n").append(indent).append("  additionalInfo=").append(additionalInfo)
				.append("\n").append(indent).append("  elementType=").append(elementType).append("\n").append(indent)
				.append("  currentRole=").append(currentRole).append("\n").append(indent).append("  value=")
				.append(value).append("\n").append(indent).append("  isStatic=").append(isStatic).append("\n")
				.append(indent).append("  valueCategory=").append(valueCategory).append("\n").append(indent)
				.append("  typeOrReturnType=").append(typeOrReturnType).append("\n").append(indent)
				.append("  objectReferenceId=").append(objectReferenceId).append("\n").append(indent)
				.append("  referenceType=").append(referenceType).append("\n").append(indent).append("  level=")
				.append(getLevel()).append("\n").append(indent).append("}").toString();
	}

	/**
	 * Builder for creating {@link UniversalElementRepresentation} instances.
	 * <p>
	 * Provides a fluent API for specifying element metadata, JDI references,
	 * hierarchy information, and object identifiers. Unspecified properties are
	 * initialized with default values.
	 * </p>
	 */
	public static class Builder {
		private ReferenceType referenceType = null;
		private ObjectReference objectReference = null;
		private String elementName = "";
		private String additionalInfo = "";
		private UniversalElementType elementType = UniversalElementType.UNKNOWN;
		private CurrentRole currentRole = CurrentRole.OUTER;
		private String value = null;
		private boolean isStatic = false;
		private ValueCategory valueCategory = ValueCategory.NOT_SPECIFIED;
		private String typeOrReturnType = "";
		private UUID uniqueId = UUID.randomUUID();
		private UUID parentUniqueId = null;
		private int level;
		private Long objectId;

		public Builder referenceType(ReferenceType referenceType) {
			this.referenceType = referenceType;
			return this;
		}

		public Builder objectReference(ObjectReference objectReference) {
			this.objectReference = objectReference;
			return this;
		}

		public Builder elementName(String elementName) {
			this.elementName = elementName;
			return this;
		}

		public Builder additionalInfo(String additionalInfo) {
			this.additionalInfo = additionalInfo;
			return this;
		}

		public Builder elementType(UniversalElementType elementType) {
			this.elementType = elementType;
			return this;
		}

		public Builder currentRole(CurrentRole currentRole) {
			this.currentRole = currentRole;
			return this;
		}

		public Builder value(String value) {
			this.value = value;
			return this;
		}

		public Builder isStatic(boolean isStatic) {
			this.isStatic = isStatic;
			return this;
		}

		public Builder valueCategory(ValueCategory valueCategory) {
			this.valueCategory = valueCategory;
			return this;
		}

		public Builder typeOrReturnType(String typeOrReturnType) {
			this.typeOrReturnType = typeOrReturnType;
			return this;
		}

		public Builder uniqueId(UUID uniqueId) {
			this.uniqueId = uniqueId;
			return this;
		}

		public Builder parentUniqueId(UUID parentUniqueId) {
			this.parentUniqueId = parentUniqueId;
			return this;
		}

		public Builder level(int level) {
			this.level = level;
			return this;
		}

		public Builder objectId(Long objectId) {
			this.objectId = objectId;
			return this;
		}

		public UniversalElementRepresentation build() {
			Tag tag = new Tag(uniqueId, parentUniqueId);
			return new UniversalElementRepresentation(tag, referenceType, objectReference, elementName, additionalInfo,
					elementType, currentRole, value, isStatic, valueCategory, typeOrReturnType, level, objectId);
		}
	}

	public static Builder builder() {
		return new Builder();
	}

	public static UniversalElementRepresentation fromObjectReference(ObjectReference reference) {
		if (reference == null) {
			return null;
		}
		ReferenceType referenceType = reference.referenceType();
		String typeName = referenceType.name();
		Long objectId = reference.uniqueID();
		return UniversalElementRepresentation.builder().referenceType(referenceType).objectReference(reference)
				.elementName(typeName).additionalInfo(String.valueOf(objectId)).elementType(UniversalElementType.CACHED)
				.currentRole(CurrentRole.INNER).value(reference.toString()).isStatic(false)
				.valueCategory(DebugUtils.determineValueCategory(reference)).typeOrReturnType(typeName)
				.objectId(objectId).build();
	}

	public static UniversalElementRepresentation fromObjectReference(ObjectReference reference, String elementName,
			String additionalInfo, UniversalElementType elementType, ValueCategory valueCategory,
			String typeOrReturnType, Long objectId) {
		if (reference == null) {
			return null;
		}
		return UniversalElementRepresentation.builder().referenceType(reference.referenceType())
				.objectReference(reference).elementName(elementName).additionalInfo(additionalInfo)
				.elementType(elementType).currentRole(CurrentRole.INNER).value(reference.toString()).isStatic(false)
				.valueCategory(valueCategory != null ? valueCategory : DebugUtils.determineValueCategory(reference))
				.typeOrReturnType(typeOrReturnType).objectId(objectId != null ? objectId : reference.uniqueID())
				.build();
	}
}