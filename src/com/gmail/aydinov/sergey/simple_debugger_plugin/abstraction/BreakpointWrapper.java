package com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction;

import java.util.Objects;

import org.eclipse.core.resources.IMarker;
import org.eclipse.debug.core.model.IBreakpoint;

import com.sun.jdi.request.BreakpointRequest;

/**
 * Wraps an Eclipse {@link IBreakpoint} and its corresponding JDI
 * {@link BreakpointRequest}, providing additional information about the
 * breakpoint's source location.
 * <p>
 * The wrapper stores the resource path and line number obtained from the
 * Eclipse breakpoint marker. These values are used to identify and compare
 * breakpoint wrappers.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public class BreakpointWrapper {
	private BreakpointRequest breakpointRequest;
	private final IBreakpoint breakpoint;
	private final String path;
	private final int line;

	/**
	 * Constructs a BreakpointWrapper.
	 *
	 * @param breakpoint        Eclipse IBreakpoint
	 * @param breakpointRequest JDI BreakpointRequest
	 */
	public BreakpointWrapper(IBreakpoint breakpoint, BreakpointRequest breakpointRequest) {
		this.breakpoint = breakpoint;
		IMarker marker = Objects.nonNull(breakpoint) ? breakpoint.getMarker() : null;
		this.path = (Objects.nonNull(marker) && Objects.nonNull(marker.getResource()))
				? marker.getResource().getFullPath().toString()
				: "";
		this.line = Objects.nonNull(marker) ? marker.getAttribute(IMarker.LINE_NUMBER, -1) : -1;
		this.breakpointRequest = breakpointRequest;
	}

	/**
	 * Returns the Eclipse breakpoint wrapped by this object.
	 *
	 * @return the wrapped Eclipse breakpoint
	 */
	public IBreakpoint getBreakpoint() {
		return breakpoint;
	}

	/**
	 * Returns the JDI breakpoint request associated with this wrapper.
	 *
	 * @return the JDI breakpoint request, or {@code null} if none is associated
	 */
	public BreakpointRequest getBreakpointRequest() {
		return breakpointRequest;
	}

	/**
	 * Sets the JDI breakpoint request associated with this wrapper.
	 *
	 * @param breakpointRequest the JDI breakpoint request
	 */
	public void setBreakpointRequest(BreakpointRequest breakpointRequest) {
		this.breakpointRequest = breakpointRequest;
	}

	/**
	 * Compares this wrapper with another object.
	 * <p>
	 * Two breakpoint wrappers are considered equal if their source paths and line
	 * numbers are equal.
	 * </p>
	 *
	 * @param obj the object to compare with
	 * @return {@code true} if the objects represent the same source location
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (!(obj instanceof BreakpointWrapper other))
			return false;
		return line == other.line && Objects.equals(path, other.path);
	}

	/**
	 * Returns a hash code based on the source path and line number.
	 *
	 * @return the hash code
	 */
	@Override
	public int hashCode() {
		return Objects.hash(path, line);
	}

	/**
	 * Returns a string identifying the breakpoint's source location.
	 *
	 * @return a string containing the resource path and line number
	 */
	@Override
	public String toString() {
		return "Breakpoint at " + path + ":" + line;
	}

	/**
	 * Returns a pretty-printed multi-line string for debugging.
	 *
	 * @return a multi-line string containing the breakpoint wrapper's source
	 *         location and associated breakpoint objects
	 */
	public String prettyPrint() {
		StringBuilder sb = new StringBuilder();
		sb.append("BreakpointWrapper {\n");
		sb.append("  path: ").append(path.isEmpty() ? "<unknown>" : path).append("\n");
		sb.append("  line: ").append(line >= 0 ? line : "<unknown>").append("\n");
		sb.append("  breakpoint: ")
				.append(Objects.nonNull(breakpoint) ? breakpoint.getClass().getSimpleName() : "<null>").append("\n");
		sb.append("  breakpointRequest: ")
				.append(Objects.nonNull(breakpointRequest) ? breakpointRequest.getClass().getSimpleName() : "<null>")
				.append("\n");
		sb.append("}");
		return sb.toString();
	}
}