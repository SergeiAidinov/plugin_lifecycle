package com.gmail.aydinov.sergey.simple_debugger_plugin.ui.utils;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Table;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.UniversalElementType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.ValueCategory;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.details.UserElementDetailDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.details.UserInstanceDetailsDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.ui.window.SimpleDebugerWindowsManager;

/**
 * Provides utility methods for common user interface operations in the
 * debugger.
 * <p>
 * This class contains methods for converting values to Java types, identifying
 * standard Java types, retrieving icons and tooltips for debugger elements,
 * adjusting popup positions to fit the screen, and formatting user object
 * information for display.
 * </p>
 * <p>
 * It also provides conversion between user instance details and inner element
 * representation DTOs.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class UiUtils {
	/**
	 * Defines the indentation used when formatting user object information.
	 */
	public static String GAP = "  ";
	/**
	 * Defines the separator used between groups of formatted user object elements.
	 */
	public static String SEPARATOR = "---------------------------------------------- \n";
	private static final Set<String> JAVA_STANDARD_TYPES = Set.of("int", "long", "short", "byte", "float", "double",
			"boolean", "char", "java.lang.Integer", "java.lang.Long", "java.lang.Short", "java.lang.Byte",
			"java.lang.Float", "java.lang.Double", "java.lang.Boolean", "java.lang.Character", "java.lang.String");

	/**
	 * Converts the specified string to the requested primitive or object type.
	 * <p>
	 * If the type is not supported or the conversion fails, the original string is
	 * returned.
	 * </p>
	 *
	 * @param value the string value to convert
	 * @param type  the target type name
	 * @return the converted value, or the original string if the type is
	 *         unsupported or conversion fails
	 */
	public static Object convertToType(String value, String type) {
		try {
			return switch (type) {
			case "int", "java.lang.Integer" -> Integer.parseInt(value);
			case "long", "java.lang.Long" -> Long.parseLong(value);
			case "short", "java.lang.Short" -> Short.parseShort(value);
			case "byte", "java.lang.Byte" -> Byte.parseByte(value);
			case "float", "java.lang.Float" -> Float.parseFloat(value);
			case "double", "java.lang.Double" -> Double.parseDouble(value);
			case "boolean", "java.lang.Boolean" -> Boolean.parseBoolean(value);
			case "char", "java.lang.Character" -> value.length() > 0 ? value.charAt(0) : '\0';
			case "java.lang.String" -> value;
			default -> value; // Fallback for unknown types.
			};
		} catch (Exception e) {
			return value; // If conversion fails, keep the value as a string.
		}
	}

	/**
	 * Checks whether the specified type is one of the supported standard Java
	 * primitive or wrapper types, including {@link String}.
	 *
	 * @param type the fully qualified or primitive name of the type to check
	 * @return {@code true} if the type is in the supported standard Java type set;
	 *         {@code false} otherwise
	 */
	public static boolean isStandartJavaType(String type) {
		return JAVA_STANDARD_TYPES.contains(type);
	}

	/**
	 * Retrieves the icon associated with the specified inner element.
	 * <p>
	 * Collections and maps receive the inspection icon. User-defined object fields
	 * receive the object inspection icon if their values are initialized and their
	 * types are not standard Java types. Other elements do not receive an icon.
	 * </p>
	 *
	 * @param dto the inner element representation
	 * @return the corresponding icon, or {@code null} if no icon applies
	 */
	public static Image getIcon(InnerElementRepresentationDTO dto) {
		if (dto == null) {
			return null;
		}
		ValueCategory category = dto.getValueCategory();
		if (category == null) {
			return null;
		}
		// 1. Collections and maps
		if (category == ValueCategory.COLLECTION || category == ValueCategory.MAP) {
			return SimpleDebugerWindowsManager.instance().icons.get("lens").getFirst();
		}
		// 2. User-defined objects only
		if (category != ValueCategory.USER_OBJECT) {
			return null;
		}
		// 3. Fields only (not local variables or methods)
		UniversalElementType type = dto.getElementType();
		if (type != UniversalElementType.FIELD) {
			return null;
		}
		// 4. The value must be initialized
		if (dto.getValue() == null) {
			return null;
		}
		// 5. Exclude standard Java types (Integer, String, etc.)
		if (UiUtils.isStandartJavaType(dto.getTypeOrReturnType())) {
			return null;
		}
		return SimpleDebugerWindowsManager.instance().icons.get("inspectIcon").getFirst();
	}

	/**
	 * Retrieves the type icon corresponding to the specified inner element.
	 * <p>
	 * The icon is selected according to the element type and, for methods and
	 * fields, whether the element is static. Reference elements are excluded.
	 * </p>
	 *
	 * @param dto the inner element representation
	 * @return the corresponding type icon, or {@code null} if the DTO is
	 *         {@code null} or represents a reference element
	 */
	public static Image getTypeIcon(InnerElementRepresentationDTO dto) {
		if (dto == null || dto.getElementType() == UniversalElementType.REFERENCE)
			return null; // REFERENCE elements are not displayed.
		String key = switch (dto.getElementType()) {
		case INTERFACE -> "interface";
		case CLASS -> "class";
		case METHOD -> dto.isStatic() ? "static_method" : "method";
		case FIELD -> dto.isStatic() ? "static_field" : "fieldIcon";
		case LOCAL_VARIABLE -> "variableIcon";
		case ENUM -> "enum";
		default -> "unknown";
		};
		PairDTO<Image, String> pair = SimpleDebugerWindowsManager.instance().icons.get(key);
		return pair != null ? pair.getFirst() : null;
	}

	/**
	 * Retrieves the icon and its associated tooltip information for the specified
	 * inner element.
	 * <p>
	 * The lookup is based on the element type and, for methods and fields, whether
	 * the element is static. If no matching entry exists, the default unknown
	 * element entry is returned.
	 * </p>
	 *
	 * @param dto the inner element representation
	 * @return the icon and tooltip pair, or {@code null} if the DTO is {@code null}
	 */
	public static PairDTO<Image, String> getTypeTooltip(InnerElementRepresentationDTO dto) {
		if (dto == null)
			return null;
		String key = switch (dto.getElementType()) {
		case INTERFACE -> "interface";
		case CLASS -> "class";
		case METHOD -> dto.isStatic() ? "static_method" : "method";
		case FIELD -> dto.isStatic() ? "static_field" : "fieldIcon";
		case LOCAL_VARIABLE -> "variableIcon";
		case ENUM -> "enum";
		default -> "unknown";
		};
		return SimpleDebugerWindowsManager.instance().icons.getOrDefault(key,
				SimpleDebugerWindowsManager.instance().icons.get("unknown"));
	}

	/**
	 * Adjusts the specified popup location so that the popup remains within the
	 * primary monitor's client area.
	 *
	 * @param root            the composite whose display provides the monitor
	 *                        information
	 * @param desiredLocation the preferred popup location
	 * @param popupSize       the dimensions of the popup
	 * @return a new point representing the adjusted popup location
	 */
	public static Point adjustToScreen(Composite root, Point desiredLocation, Point popupSize) {
		Display display = root.getDisplay();
		Rectangle screen = display.getPrimaryMonitor().getClientArea();
		int x = desiredLocation.x;
		int y = desiredLocation.y;
		if (x + popupSize.x > screen.x + screen.width) {
			x = screen.x + screen.width - popupSize.x;
		}
		if (y + popupSize.y > screen.y + screen.height) {
			y = screen.y + screen.height - popupSize.y;
		}
		if (x < screen.x) {
			x = screen.x;
		}
		if (y < screen.y) {
			y = screen.y;
		}
		return new Point(x, y);
	}

	/**
	 * Builds a textual representation of the specified user object.
	 * <p>
	 * The resulting text includes the object's field name and type, followed by its
	 * fields, methods, and other elements grouped by their respective categories.
	 * </p>
	 *
	 * @param dto the user instance details to format
	 * @return the formatted textual representation of the user object
	 */
	public static String buildUserObjectText(UserInstanceDetailsDTO dto) {
		StringBuilder info = new StringBuilder();
		info.append("Field name: ").append(dto.getFieldName()).append("\n");
		info.append("Field type: ").append(dto.getTypeName()).append("\n\n");
		info.append("INFO:\nFields:\n");
		addGroupOfElements(info, dto.getInnerElementsByGroups().get(1), List.of("name: ", "type: ", "value: "));
		info.append("Methods:\n");
		addGroupOfElements(info, dto.getInnerElementsByGroups().get(2), List.of("name: ", "return type: ", ""));
		info.append("Others:\n");
		addGroupOfElements(info, dto.getInnerElementsByGroups().get(3), List.of("name: ", "type: ", "value: "));
		return info.toString();
	}

	private static void addGroupOfElements(StringBuilder stringBuilder, List<UserElementDetailDTO> list,
			List<String> markers) {
		for (int outer = 0; outer < list.size(); outer++) {
			UserElementDetailDTO innerElement = list.get(outer);
			for (int i = 0; i < markers.size(); i++) {
				String announce = markers.get(i);
				if (i == 0) {
					Optional.ofNullable(announce).ifPresent(e -> stringBuilder.append(GAP).append(announce)
							.append(innerElement.getName()).append("\n"));
				} else if (i == 1) {
					Optional.ofNullable(announce).ifPresent(e -> stringBuilder.append(GAP).append(announce)
							.append(innerElement.getTypeOrReturnType()).append("\n"));
				} else if (i == 2) {
					Optional.ofNullable(announce).ifPresent(e -> stringBuilder.append(GAP).append(announce)
							.append(innerElement.getValue()).append("\n"));
				}
				if (i == 2 && (list.size() - outer != 1))
					stringBuilder.append("\n");
			}
		}
		stringBuilder.append(SEPARATOR + "\n");
	}

	/**
	 * Determines the index of the table column located at the specified horizontal
	 * coordinate.
	 *
	 * @param table the table whose columns are examined
	 * @param x     the horizontal coordinate relative to the table
	 * @return the index of the column containing the coordinate, or the index of
	 *         the last column if the coordinate is beyond all column boundaries
	 */
	public static int getColumnIndexAtPoint(Table table, int x) {
		int offset = 0;
		for (int i = 0; i < table.getColumnCount(); i++) {
			offset += table.getColumn(i).getWidth();
			if (x < offset)
				return i;
		}
		return table.getColumnCount() - 1;
	}

	/**
	 * Converts the specified user instance details into an inner element
	 * representation DTO.
	 * <p>
	 * The resulting DTO represents the user instance as a field containing the
	 * object's textual representation and preserves its identifying information.
	 * </p>
	 *
	 * @param dto the user instance details to convert
	 * @return the corresponding inner element representation DTO
	 */
	public static InnerElementRepresentationDTO convertUserInstanceToInnerDTO(UserInstanceDetailsDTO dto) {
		return InnerElementRepresentationDTO.InnerElementRepresentationDTOFactory
				.fromElement(UniversalElementRepresentation.builder().elementName(dto.getFieldName())
						.elementType(UniversalElementType.FIELD).value(dto.toString())
						.valueCategory(ValueCategory.USER_OBJECT).uniqueId(dto.getTag().getUniqueId())
						.parentUniqueId(dto.getTag().getParentId()).objectId(dto.getObjectId()).build());
	}
}