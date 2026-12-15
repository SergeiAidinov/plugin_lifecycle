package com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto;

import java.util.Objects;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.ElementReference;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation.Tag;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.UniversalElementType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.ValueCategory;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.details.UserInstanceDetailsDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection.ArrayPageDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.utils.DebugUtils;
import com.sun.jdi.ObjectReference;

/**
 * Represents an element of the target application in a format suitable for
 * presentation in the debugger user interface.
 * <p>
 * An element can represent a field, method, local variable, collection element,
 * or another entity exposed by the debugger's internal representation model.
 * This DTO transfers the information required by the UI without exposing JDI
 * objects directly.
 * </p>
 * <p>
 * Stores the element's identifying information, type classification, value,
 * associated object identifier, and nesting level. The {@code valueCategory}
 * and {@code elementType} fields provide complementary classifications of the
 * represented element, while {@code typeOrReturnType} stores its declared type
 * or method return type, depending on the element.
 * </p>
 * <p>
 * The nested {@link InnerElementRepresentationDTOFactory} provides conversion
 * methods for creating instances from different types of internal debugger
 * representations and inspection-related DTOs.
 * </p>
 * <p>
 * Equality and hash code are based on the element's additional information,
 * name, element type, type or return type, static modifier, value, value
 * category, and object identifier. The tag and nesting level are not
 * considered.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class InnerElementRepresentationDTO implements Comparable<InnerElementRepresentationDTO> {
	private final Tag tag;
	private final String elementName;
	private final String additionalInfo;
	private final UniversalElementType elementType;
	private String value;
	private final boolean isStatic;
	private final ValueCategory valueCategory;
	private final String typeOrReturnType;
	private final int level;
	private final Long objectId;

	/**
	 * Creates an element representation with the specified attributes.
	 *
	 * @param tag              the tag identifying the represented element
	 * @param elementName      the name of the represented element
	 * @param additionalInfo   additional information associated with the element
	 * @param elementType      the classification of the represented element
	 * @param value            the string representation of the element's value
	 * @param isStatic         {@code true} if the represented element is static
	 * @param valueCategory    the category of the represented value
	 * @param typeOrReturnType the declared type or method return type
	 * @param level            the nesting level of the element
	 * @param objectId         the identifier of the associated target application
	 *                         object, or {@code null} if no object identifier is
	 *                         available
	 */
	protected InnerElementRepresentationDTO(Tag tag, String elementName, String additionalInfo,
			UniversalElementType elementType, String value, boolean isStatic, ValueCategory valueCategory,
			String typeOrReturnType, int level, Long objectId) {
		this.tag = tag;
		this.elementName = elementName;
		this.additionalInfo = additionalInfo;
		this.elementType = elementType;
		this.value = value;
		this.isStatic = isStatic;
		this.valueCategory = valueCategory;
		this.typeOrReturnType = typeOrReturnType;
		this.level = level;
		this.objectId = objectId;
	}

	public Tag getTag() {
		return tag;
	}

	public String getElementName() {
		return elementName;
	}

	public String getAdditionalInfo() {
		return additionalInfo;
	}

	public UniversalElementType getElementType() {
		return elementType;
	}

	public String getValue() {
		return value;
	}

	public ValueCategory getValueCategory() {
		return valueCategory;
	}

	public boolean isStatic() {
		return isStatic;
	}

	public String getTypeOrReturnType() {
		return typeOrReturnType;
	}

	public int getLevel() {
		return level;
	}

	public Long getObjectId() {
		return objectId;
	}

	/**
	 * Updates the string representation of the element's value.
	 *
	 * @param value the new value representation
	 */
	public void setValue(String value) {
		this.value = value;
	}

	/**
	 * Returns a string representation of this element, including its identifying
	 * information, classification, value, and nesting level.
	 *
	 * @return a string representation of this element
	 */
	@Override
	public String toString() {
		return "InnerElementRepresentationDTO {" + "tag=" + tag + ", elementName='" + elementName + '\''
				+ ", additionalInfo='" + additionalInfo + '\'' + ", elementType=" + elementType + ", value='" + value
				+ '\'' + ", isStatic=" + isStatic + ", valueCategory=" + valueCategory + ", typeOrReturnType='"
				+ typeOrReturnType + '\'' + ", level=" + level + ", objectId=" + objectId + '}';
	}

	/**
	 * Computes the hash code using the same attributes considered by
	 * {@link #equals(Object)}.
	 *
	 * @return the hash code of this element representation
	 */
	@Override
	public int hashCode() {
		return Objects.hash(additionalInfo, elementName, elementType, typeOrReturnType, isStatic, value, valueCategory,
				objectId);
	}

	/**
	 * Compares this representation with another object for equality.
	 * <p>
	 * Two instances are considered equal if they have the same additional
	 * information, element name, element type, type or return type, static
	 * modifier, value, value category, and object identifier. The tag and nesting
	 * level are not considered.
	 * </p>
	 *
	 * @param obj the object to compare with
	 * @return {@code true} if the specified object is equal to this instance;
	 *         {@code false} otherwise
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null || getClass() != obj.getClass())
			return false;
		InnerElementRepresentationDTO other = (InnerElementRepresentationDTO) obj;
		return Objects.equals(additionalInfo, other.additionalInfo) && Objects.equals(elementName, other.elementName)
				&& elementType == other.elementType && Objects.equals(typeOrReturnType, other.typeOrReturnType)
				&& isStatic == other.isStatic && Objects.equals(value, other.value)
				&& valueCategory == other.valueCategory && Objects.equals(objectId, other.objectId);
	}

	/**
	 * Compares this element representation with another for ordering.
	 * <p>
	 * Elements are compared first by the ordinal values of their element types,
	 * then by their names without regard to case, and finally by their type or
	 * return type, also without regard to case.
	 * </p>
	 * <p>
	 * A {@code null} argument is considered smaller than this instance.
	 * </p>
	 *
	 * @param other the element representation to compare with
	 * @return a negative integer, zero, or a positive integer as this instance is
	 *         less than, equal to, or greater than the specified instance
	 */
	@Override
	public int compareTo(InnerElementRepresentationDTO other) {
		if (other == null)
			return 1;
		int typeCompare = Integer.compare(this.elementType.ordinal(), other.elementType.ordinal());
		if (typeCompare != 0)
			return typeCompare;
		int nameCompare = this.elementName.compareToIgnoreCase(other.elementName);
		if (nameCompare != 0)
			return nameCompare;
		return this.typeOrReturnType.compareToIgnoreCase(other.typeOrReturnType);
	}
	// =========================================================
	// Factory
	// =========================================================

	/**
	 * Provides factory methods for creating {@link InnerElementRepresentationDTO}
	 * instances from different internal debugger representations and
	 * inspection-related data objects.
	 * <p>
	 * Each factory method converts its input into the common representation
	 * expected by the debugger user interface.
	 * </p>
	 */
	public static final class InnerElementRepresentationDTOFactory {
		private InnerElementRepresentationDTOFactory() {
		}

		/**
		 * Creates an element representation from an internal element representation.
		 * <p>
		 * Supports {@link UniversalElementRepresentation} and {@link ElementReference}
		 * instances. Other implementations are represented using their tag and element
		 * name, with unknown classification and empty additional information and value.
		 * </p>
		 *
		 * @param element the internal element representation to convert
		 * @return the corresponding element representation, or {@code null} if the
		 *         supplied element is {@code null}
		 */
		public static InnerElementRepresentationDTO fromElement(AbstractElementRepresentation element) {
			if (element == null)
				return null;
			if (element instanceof UniversalElementRepresentation u) {
				return fromUniversal(u);
			}
			if (element instanceof ElementReference ref) {
				return fromReference(ref);
			}
			return new InnerElementRepresentationDTO(element.getTag(), element.getElementName(), "",
					UniversalElementType.UNKNOWN, "", false, ValueCategory.UNKNOWN, "", 0, null);
		}

		/**
		 * Creates an element representation from user instance field details.
		 * <p>
		 * The resulting representation is classified as a field containing a user
		 * object. Its value describes an instance of the field's declared type and
		 * includes the associated object identifier.
		 * </p>
		 *
		 * @param dto the user instance details to convert
		 * @return the corresponding element representation, or {@code null} if the
		 *         supplied DTO is {@code null}
		 */
		public static InnerElementRepresentationDTO fromUserInstanceDetails(UserInstanceDetailsDTO dto) {
			if (dto == null)
				return null;
			Long objectId = dto.getObjectId();
			String additionalInfo = objectId == null ? "<null>" : String.valueOf(objectId);
			return new InnerElementRepresentationDTO(dto.getTag(), dto.getFieldName(), additionalInfo,
					UniversalElementType.FIELD, "instance of " + dto.getTypeName() + "(id=" + objectId + ")", false, // Usually
																														// not
																														// static
					ValueCategory.USER_OBJECT, dto.getTypeName(), 0, // Level can be passed later
					objectId);
		}

		/**
		 * Creates an element representation from an array page DTO.
		 * <p>
		 * The resulting representation describes the collection as a collection element
		 * and includes its total size in the displayed value. If the element name or
		 * type is not provided by the page DTO, default values are used.
		 * </p>
		 *
		 * @param page the array page data to convert
		 * @return the corresponding element representation, or {@code null} if the
		 *         supplied page DTO is {@code null}
		 */
		public static InnerElementRepresentationDTO fromArrayPage(ArrayPageDTO page) {
			if (page == null)
				return null;
			String name = page.getElementName() != null ? page.getElementName() : "Collection";
			String type = page.getElementType() != null ? page.getElementType() : "java.util.Collection";
			return new InnerElementRepresentationDTO(null, // tag
					name, // elementName
					String.valueOf(page.getObjectId()), // additionalInfo
					UniversalElementType.COLLECTION_ELEMENT, // elementType
					name + " (size=" + page.getTotalElements() + ")", // value
					false, // isStatic
					ValueCategory.COLLECTION, // valueCategory
					type, // typeOrReturnType
					0, // level
					page.getObjectId() // objectId
			);
		}

		private static InnerElementRepresentationDTO fromUniversal(UniversalElementRepresentation element) {
			Long objectId = null;
			if (element.getObjectReference() != null) {
				objectId = element.getObjectReference().uniqueID();
			}
			String additionalInfo = objectId == null ? "<null>" : String.valueOf(objectId);
			return new InnerElementRepresentationDTO(element.getTag(), element.getElementName(), additionalInfo,
					element.getElementType(), element.getValue(), element.isStatic(), element.getValueCategory(),
					element.getTypeOrReturnType(), element.getLevel(), objectId);
		}

		private static InnerElementRepresentationDTO fromReference(ElementReference ref) {
			return new InnerElementRepresentationDTO(ref.getTag(), ref.getElementName(), "reference",
					UniversalElementType.REFERENCE, "", false, ValueCategory.AUXILIARY, "", ref.getLevel(), null);
		}

		/**
		 * Creates an element representation from a map entry DTO.
		 * <p>
		 * The resulting representation is classified as a field and uses the map
		 * entry's name, value, value category, type name, and object identifier.
		 * </p>
		 *
		 * @param dto the map entry data to convert
		 * @return the corresponding element representation, or {@code null} if the
		 *         supplied DTO is {@code null}
		 */
		public static InnerElementRepresentationDTO fromMapEntry(MapEntryDTO dto) {
			if (dto == null)
				return null;
			Long objectId = dto.getObjectId();
			return new InnerElementRepresentationDTO(null, dto.getElementName(),
					objectId == null ? "<null>" : String.valueOf(objectId), UniversalElementType.FIELD, dto.getValue(),
					false, dto.getValueCategory(), dto.getTypeName(), 0, objectId);
		}

		/**
		 * Creates an element representation from a JDI object reference.
		 * <p>
		 * The resulting representation is classified as a cached element. Its name and
		 * type information are obtained from the reference type, its value is obtained
		 * from the reference's string representation, and its value category is
		 * determined by {@link DebugUtils#determineValueCategory(ObjectReference)}.
		 * </p>
		 *
		 * @param reference the JDI object reference to convert
		 * @return the corresponding element representation, or {@code null} if the
		 *         supplied reference is {@code null}
		 */
		public static InnerElementRepresentationDTO fromObjectReference(ObjectReference reference) {
			if (reference == null) {
				return null;
			}
			String typeName = reference.referenceType().name();
			Long objectId = reference.uniqueID();
			return new InnerElementRepresentationDTO(null, // tag
					typeName, // elementName
					String.valueOf(objectId), // additionalInfo
					UniversalElementType.CACHED, // elementType
					reference.toString(), // value
					false, // isStatic
					DebugUtils.determineValueCategory(reference), typeName, // typeOrReturnType
					0, // level
					objectId);
		}
	}
}