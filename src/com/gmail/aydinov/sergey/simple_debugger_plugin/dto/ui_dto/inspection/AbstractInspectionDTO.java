package com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection;

import java.util.List;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation.Tag;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.BreadCrumbDTO;

/**
 * Base class for inspection DTOs.
 * <p>
 * Stores metadata identifying the inspected element, its name and type, the
 * breadcrumb path used for navigation in the debugger user interface, and the
 * identifier of the associated target object.
 * </p>
 * <p>
 * The breadcrumb path can be updated after the DTO has been created.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public abstract class AbstractInspectionDTO {
	/**
	 * Identifies the inspected element.
	 */
	private final Tag tag;
	/**
	 * The display name of the inspected element.
	 */
	private final String elementName;
	/**
	 * The type of the inspected element.
	 */
	private final String elementType;
	/**
	 * The breadcrumb path used for navigation from the root element to the
	 * currently inspected element.
	 */
	private List<PairDTO<Integer, BreadCrumbDTO>> breadcrumbs; // breadcrumb path for UI
	/**
	 * The identifier of the associated target object.
	 */
	private final Long objectId;

	/**
	 * Creates an inspection DTO with the specified element metadata and breadcrumb
	 * path.
	 *
	 * @param tag         the tag identifying the inspected element
	 * @param elementName the display name of the inspected element
	 * @param elementType the type of the inspected element
	 * @param breadcrumbs the breadcrumb items representing the navigation path from
	 *                    the root element
	 * @param objectId    the identifier of the associated target object
	 */
	protected AbstractInspectionDTO(Tag tag, String elementName, String elementType,
			List<PairDTO<Integer, BreadCrumbDTO>> breadcrumbs, Long objectId) {
		this.tag = tag;
		this.elementName = elementName;
		this.elementType = elementType;
		this.breadcrumbs = breadcrumbs;
		this.objectId = objectId;
	}

	/**
	 * Returns the tag identifying the inspected element.
	 *
	 * @return the element tag
	 */
	public Tag getTag() {
		return tag;
	}

	/**
	 * Returns the display name of the inspected element.
	 *
	 * @return the element name
	 */
	public String getElementName() {
		return elementName;
	}

	/**
	 * Returns the type of the inspected element.
	 *
	 * @return the element type
	 */
	public String getElementType() {
		return elementType;
	}

	/**
	 * Returns the breadcrumb path from the root element to the currently inspected
	 * element for display in the debugger user interface.
	 *
	 * @return the breadcrumb path
	 */
	public List<PairDTO<Integer, BreadCrumbDTO>> getBreadcrumbs() {
		return breadcrumbs;
	}

	/**
	 * Replaces the breadcrumb path used for navigation in the debugger user
	 * interface.
	 *
	 * @param breadCrumbs the new breadcrumb path
	 */
	public void setBreadcrumbs(List<PairDTO<Integer, BreadCrumbDTO>> breadCrumbs) {
		this.breadcrumbs = breadCrumbs;
	}

	/**
	 * Returns the identifier of the associated target object.
	 *
	 * @return the object identifier
	 */
	public Long getObjectId() {
		return objectId;
	}
}