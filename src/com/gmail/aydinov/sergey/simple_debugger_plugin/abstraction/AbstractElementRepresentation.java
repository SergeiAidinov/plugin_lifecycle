package com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction;

import java.util.Objects;
import java.util.UUID;

import com.sun.jdi.ObjectReference;

/**
 * Defines the common base representation for elements of the target application
 * at a breakpoint.
 * <p>
 * Each representation contains:
 * </p>
 * <ul>
 * <li>a {@link Tag} identifying the element and its parent in the
 * representation hierarchy;</li>
 * <li>an optional JDI {@link ObjectReference} to the corresponding runtime
 * object;</li>
 * <li>the element's level in the representation hierarchy.</li>
 * </ul>
 * <p>
 * Concrete subclasses provide the element-specific name through
 * {@link #getElementName()}.
 * </p>
 *
 * @since 2.0
 */
public abstract class AbstractElementRepresentation {
	private final Tag tag;
	private final ObjectReference objectReference;
	private final int level;

	/**
	 * Creates an element representation.
	 *
	 * @param tag             the tag identifying this element and its parent
	 * @param objectReference the JDI reference to the corresponding runtime object,
	 *                        or {@code null} if the element does not represent an
	 *                        object
	 * @param level           the element's level in the representation hierarchy
	 */
	protected AbstractElementRepresentation(Tag tag, ObjectReference objectReference, int level) {
		this.tag = tag;
		this.objectReference = objectReference;
		this.level = level;
	}

	/**
	 * Returns the tag identifying this element and its parent.
	 *
	 * @return the element's tag
	 */
	public Tag getTag() {
		return tag;
	}

	/**
	 * Returns the JDI reference to the runtime object represented by this element.
	 *
	 * @return the object reference, or {@code null} if no object reference is
	 *         associated with this element
	 */
	public ObjectReference getObjectReference() {
		return objectReference;
	}

	/**
	 * Returns the element's level in the representation hierarchy.
	 *
	 * @return the element's hierarchy level
	 */
	public int getLevel() {
		return level;
	}

	@Override
	public String toString() {
		return "AbstractElementRepresentation [tag=" + tag + ", objectReference=" + objectReference + "]";
	}

	/**
	 * Returns the name of this element.
	 *
	 * @return the element's name
	 */
	public abstract String getElementName();

	/**
	 * Identifies an element within the target application's representation and
	 * establishes its relationship with its parent element.
	 * <p>
	 * Each tag consists of two UUIDs:
	 * </p>
	 * <ul>
	 * <li>{@code uniqueId} uniquely identifies the element;</li>
	 * <li>{@code parentId} identifies the parent element in the representation
	 * hierarchy, or is {@code null} for top-level elements.</li>
	 * </ul>
	 * <p>
	 * Two tags are considered equal if both their unique identifiers and parent
	 * identifiers are equal.
	 * </p>
	 */
	public static final class Tag {
		private final UUID uniqueId;
		private final UUID parentId;

		/**
		 * Creates a tag for an element in the representation hierarchy.
		 *
		 * @param uniqueId the unique identifier of the element
		 * @param parentId the identifier of its parent element, or {@code null} if the
		 *                 element is at the top level
		 */
		public Tag(UUID uniqueId, UUID parentId) {
			this.uniqueId = uniqueId;
			this.parentId = parentId;
		}

		/**
		 * Returns the unique identifier of this element.
		 *
		 * @return the element's UUID
		 */
		public UUID getUniqueId() {
			return uniqueId;
		}

		/**
		 * Returns the identifier of the parent element.
		 *
		 * @return the parent element's UUID, or {@code null} if this element is at the
		 *         top level
		 */
		public UUID getParentId() {
			return parentId;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null || getClass() != obj.getClass())
				return false;
			Tag other = (Tag) obj;
			return Objects.equals(uniqueId, other.uniqueId) && Objects.equals(parentId, other.parentId);
		}

		@Override
		public int hashCode() {
			return Objects.hash(uniqueId, parentId);
		}

		@Override
		public String toString() {
			return "Tag{uniqueId=" + uniqueId + ", parentId=" + parentId + "}";
		}
	}
}