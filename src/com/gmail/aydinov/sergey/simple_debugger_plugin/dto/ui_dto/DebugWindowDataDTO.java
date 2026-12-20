package com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto;

import java.util.List;
import java.util.Map;

import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.MethodCallInStackDTO;

/**
 * Represents the data required to populate the main debugger window.
 * <p>
 * This DTO is created from a {@code UniversalElementRepresentation} and
 * provides a UI-oriented representation of the debugging information. It allows
 * data to be transferred to the user interface without exposing JDI objects
 * directly.
 * </p>
 * <p>
 * Contains the current source line number, method name, call stack information,
 * and a hierarchical representation of the top-level elements and their
 * subordinate elements.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class DebugWindowDataDTO {
	private final int lineNumber;
	private final String methodName;
	private final List<MethodCallInStackDTO> compileStackInfo;
	private final Map<InnerElementRepresentationDTO, List<InnerElementRepresentationDTO>> topElementsWithSubordinates;

	/**
	 * Creates a data transfer object containing the information to be displayed in
	 * the main debugger window.
	 *
	 * @param lineNumber       the source line number associated with the current
	 *                         execution point
	 * @param methodName       the name of the method associated with the current
	 *                         execution point
	 * @param compileStackInfo the call stack information
	 * @param innerElementDTOs the top-level elements mapped to their subordinate
	 *                         elements
	 */
	public DebugWindowDataDTO(int lineNumber, String methodName, List<MethodCallInStackDTO> compileStackInfo,
			Map<InnerElementRepresentationDTO, List<InnerElementRepresentationDTO>> innerElementDTOs) {
		super();
		this.lineNumber = lineNumber;
		this.methodName = methodName;
		this.compileStackInfo = compileStackInfo;
		this.topElementsWithSubordinates = innerElementDTOs;
	}

	public int getLineNumber() {
		return lineNumber;
	}

	public String getMethodName() {
		return methodName;
	}

	public List<MethodCallInStackDTO> getCompileStackInfo() {
		return compileStackInfo;
	}

	public Map<InnerElementRepresentationDTO, List<InnerElementRepresentationDTO>> getTopElementsWithSubordinates() {
		return topElementsWithSubordinates;
	}

	/**
	 * Returns a formatted string representation of the debugging window data,
	 * including call stack information and the hierarchical element structure.
	 *
	 * @return a formatted representation of this DTO
	 */
	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append("DebugWindowDataDTO {\n");
		sb.append("  lineNumber: ").append(lineNumber).append(",\n");
		sb.append("  methodName: ").append(methodName).append(",\n");
		sb.append("  compileStackInfo:\n");
		if (compileStackInfo != null && !compileStackInfo.isEmpty()) {
			for (MethodCallInStackDTO call : compileStackInfo) {
				sb.append("    - ").append(call).append("\n");
			}
		} else {
			sb.append("    (empty)\n");
		}
		sb.append("  topElementsWithSubordinates:\n");
		if (topElementsWithSubordinates != null && !topElementsWithSubordinates.isEmpty()) {
			for (Map.Entry<InnerElementRepresentationDTO, List<InnerElementRepresentationDTO>> entry : topElementsWithSubordinates
					.entrySet()) {
				InnerElementRepresentationDTO top = entry.getKey();
				List<InnerElementRepresentationDTO> subs = entry.getValue();
				sb.append(formatElement(top));
				if (subs != null && !subs.isEmpty()) {
					for (InnerElementRepresentationDTO sub : subs) {
						sb.append(formatElement(sub));
					}
				}
			}
		} else {
			sb.append("    (empty)\n");
		}
		sb.append("}");
		return sb.toString();
	}

	// Formats a single element with indentation based on its level.
	private String formatElement(InnerElementRepresentationDTO elem) {
		String indent = "    ".repeat(Math.max(1, elem.getLevel()));
		return String.format(
				"%s→ %s [type=%s, valueCategory=%s, typeOrReturnType=%s, isStatic=%b, level=%d, value=%s]\n", indent,
				elem.getElementName(), elem.getElementType(), elem.getValueCategory(), elem.getTypeOrReturnType(),
				elem.isStatic(), elem.getLevel(), elem.getValue());
	}
}