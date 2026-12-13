package com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.eclipse.core.resources.IMarker;
import org.eclipse.core.runtime.CoreException;
import org.eclipse.debug.core.IBreakpointManager;
import org.eclipse.debug.core.model.IBreakpoint;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.DebuggerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.logging.SimpleDebuggerLogger;
import com.sun.jdi.AbsentInformationException;
import com.sun.jdi.Location;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.VMDisconnectedException;
import com.sun.jdi.request.BreakpointRequest;
import com.sun.jdi.request.EventRequestManager;

/**
 * Manages the representation and lifecycle of breakpoints in the target
 * application, maintaining the association between Eclipse breakpoints and
 * their corresponding JDI {@link BreakpointRequest} objects.
 * <p>
 * The class maintains a single collection of {@link BreakpointWrapper}
 * instances. Each wrapper stores an Eclipse breakpoint and its associated JDI
 * request. If the target class has not yet been loaded, the breakpoint is
 * stored without a JDI request and activated when the class becomes available.
 * </p>
 * <p>
 * The class also supports refreshing registered breakpoints, activating pending
 * breakpoints, and removing JDI requests during breakpoint deletion or refresh
 * operations.
 * </p>
 * <p>
 * A pending breakpoint is an Eclipse breakpoint that has been registered but
 * does not yet have an associated JDI {@link BreakpointRequest} because the
 * corresponding target class has not been loaded into the virtual machine. Such
 * breakpoints are activated when the target class becomes available.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public class TargetApplicationBreakpointRepresentation implements BreakpointSubscriber {
	private static TargetApplicationBreakpointRepresentation INSTANCE;
	private final IBreakpointManager breakpointManager;
	private final Set<BreakpointWrapper> breakpoints = ConcurrentHashMap.newKeySet();

	private TargetApplicationBreakpointRepresentation(IBreakpointManager breakpointManager) {
		this.breakpointManager = Objects.requireNonNull(breakpointManager, "IBreakpointManager must not be null");
	}

	/**
	 * Creates and initializes the singleton instance using the specified Eclipse
	 * breakpoint manager.
	 *
	 * @param breakpointManager the Eclipse breakpoint manager
	 * @return the newly created singleton instance
	 * @throws IllegalStateException if the singleton has already been created
	 * @throws NullPointerException  if {@code breakpointManager} is {@code null}
	 */
	public static synchronized TargetApplicationBreakpointRepresentation getInstanceFor(
			IBreakpointManager breakpointManager) {
		if (INSTANCE != null) {
			throw new IllegalStateException("TargetApplicationBreakpointRepresentation has already been created");
		}
		INSTANCE = new TargetApplicationBreakpointRepresentation(breakpointManager);
		return INSTANCE;
	}

	/**
	 * Returns the previously initialized singleton instance.
	 *
	 * @return the singleton instance
	 * @throws IllegalStateException if the singleton has not been created yet
	 */
	public static TargetApplicationBreakpointRepresentation getInstance() {
		if (INSTANCE == null) {
			throw new IllegalStateException("TargetApplicationBreakpointRepresentation has not been created yet");
		}
		return INSTANCE;
	}
	// ======================================================================
	// BreakpointSubscriber
	// ======================================================================

	/**
	 * Registers an Eclipse breakpoint in the target application.
	 * <p>
	 * If the corresponding target class is already loaded, a JDI breakpoint request
	 * is created and enabled immediately. Otherwise, the breakpoint is registered
	 * as pending and activated when the class becomes available.
	 * </p>
	 *
	 * @param iBreakpoint the Eclipse breakpoint to register
	 */
	@Override
	public synchronized void addBreakepoint(IBreakpoint iBreakpoint) {
		if (Objects.isNull(iBreakpoint))
			return;
		if (DebuggerContext.context().isInTerminalState())
			return;
		if (breakpoints.stream().anyMatch(b -> b.getBreakpoint().equals(iBreakpoint)))
			return;
		Optional<Location> locationOptional = findLocation(iBreakpoint);
		if (locationOptional.isPresent()) {
			BreakpointRequest breakpointRequest = TargetVirtualMachineRepresentation.getInstance().getVirtualMachine()
					.eventRequestManager().createBreakpointRequest(locationOptional.get());
			breakpointRequest.enable();
			breakpoints.add(new BreakpointWrapper(iBreakpoint, breakpointRequest));
		} else {
			// Class is not loaded yet
			breakpoints.add(new BreakpointWrapper(iBreakpoint, null));
		}
	}

	/**
	 * Removes an Eclipse breakpoint and its associated JDI breakpoint request from
	 * the target application.
	 *
	 * @param iBreakpoint the Eclipse breakpoint to remove
	 */
	@Override
	public synchronized void deleteBreakepoint(IBreakpoint iBreakpoint) {
		if (DebuggerContext.context().isInTerminalState())
			return;
		BreakpointWrapper toDelete = null;
		for (BreakpointWrapper wrapper : breakpoints) {
			if (wrapper.getBreakpoint().equals(iBreakpoint)) {
				toDelete = wrapper;
				try {
					iBreakpoint.setEnabled(false);
				} catch (CoreException e) {
					e.printStackTrace();
				}
				EventRequestManager erm = TargetVirtualMachineRepresentation.getInstance().getVirtualMachine()
						.eventRequestManager();
				for (BreakpointRequest br : erm.breakpointRequests()) {
					if (br.equals(wrapper.getBreakpointRequest())) {
						erm.deleteEventRequest(br);
					}
				}
			}
		}
		if (toDelete != null)
			breakpoints.remove(toDelete);
	}

	/**
	 * Replaces an existing breakpoint registration by deleting the old registration
	 * and adding the updated breakpoint.
	 *
	 * @param iBreakpoint the Eclipse breakpoint whose registration has changed
	 */
	@Override
	public synchronized void changeBreakpoint(IBreakpoint iBreakpoint) {
		if (DebuggerContext.context().isInTerminalState())
			return;
		deleteBreakepoint(iBreakpoint);
		addBreakepoint(iBreakpoint);
	}

	// ======================================================================
	// Lifecycle
	// ======================================================================
	/**
	 * Activates pending breakpoints belonging to the specified target class.
	 * <p>
	 * For each pending breakpoint whose declaring type matches the prepared class,
	 * the corresponding JDI breakpoint request is created, enabled, and stored in
	 * its {@link BreakpointWrapper}.
	 * </p>
	 *
	 * @param referenceType the class prepared in the target virtual machine
	 */
	public synchronized void onClassPrepared(ReferenceType referenceType) {
		for (BreakpointWrapper wrapper : breakpoints) {
			if (wrapper.getBreakpointRequest() != null)
				continue;
			IBreakpoint iBreakpoint = wrapper.getBreakpoint();
			String typeName = getTypeName(iBreakpoint);
			if (!Objects.equals(typeName, referenceType.name()))
				continue;
			Optional<Location> locationOptional = findLocation(iBreakpoint);
			if (locationOptional.isEmpty())
				continue;
			BreakpointRequest br = TargetVirtualMachineRepresentation.getInstance().getVirtualMachine()
					.eventRequestManager().createBreakpointRequest(locationOptional.get());
			br.enable();
			wrapper.setBreakpointRequest(br);
		}
	}

	/**
	 * Refreshes all registered breakpoints using the breakpoints currently managed
	 * by Eclipse.
	 * <p>
	 * Existing JDI requests are deleted, the internal collection is cleared, and
	 * the current Eclipse breakpoints are registered again.
	 * </p>
	 */
	public synchronized void refreshBreakpoints() {
		if (DebuggerContext.context().isInTerminalState())
			return;
		SimpleDebuggerLogger.info("=== REFRESH BREAKPOINTS STARTED ===");
		for (BreakpointWrapper wrapper : breakpoints) {
			deleteJdiRequest(wrapper);
		}
		breakpoints.clear();
		IBreakpoint[] eclipseBreakpoints = breakpointManager.getBreakpoints();
		SimpleDebuggerLogger.info("ECLIPSE BREAKPOINTS COUNT: " + eclipseBreakpoints.length);
		for (IBreakpoint breakpoint : eclipseBreakpoints) {
			try {
				SimpleDebuggerLogger.info("ECLIPSE BREAKPOINT: enabled=" + breakpoint.isEnabled() + ", type="
						+ getTypeName(breakpoint) + ", line=" + getLineNumber(breakpoint));
			} catch (CoreException e) {
				SimpleDebuggerLogger.error("Cannot read breakpoint state", e);
			}
			addBreakepoint(breakpoint);
		}
		SimpleDebuggerLogger.info("REGISTERED BREAKPOINTS COUNT: " + breakpoints.size());
		for (BreakpointWrapper wrapper : breakpoints) {
			SimpleDebuggerLogger.info("REGISTERED BREAKPOINT: type=" + getTypeName(wrapper.getBreakpoint()) + ", line="
					+ getLineNumber(wrapper.getBreakpoint()) + ", JDI REQUEST="
					+ (wrapper.getBreakpointRequest() == null ? "NULL" : "CREATED"));
		}
		SimpleDebuggerLogger.info("=== REFRESH BREAKPOINTS FINISHED ===");
	}

	/**
	 * Attempts to activate all pending breakpoints whose target classes have become
	 * available.
	 * <p>
	 * Already registered JDI requests are left unchanged. Pending breakpoints for
	 * which a corresponding location can now be found are activated. Monitoring
	 * stops if the target virtual machine is disconnected.
	 * </p>
	 * <p>
	 * A pending breakpoint is an Eclipse breakpoint that has been registered but
	 * does not yet have an associated JDI {@link BreakpointRequest} because the
	 * corresponding target class has not been loaded into the virtual machine. Such
	 * breakpoints are activated when the target class becomes available.
	 * </p>
	 */
	public synchronized void refreshPendingBreakpoints() {
		if (DebuggerContext.context().isInTerminalState())
			return;
		try {
			for (BreakpointWrapper wrapper : breakpoints) {
				// Do not touch already registered JDI requests.
				if (wrapper.getBreakpointRequest() != null)
					continue;
				Optional<Location> locationOptional = findLocation(wrapper.getBreakpoint());
				if (locationOptional.isEmpty())
					continue;
				BreakpointRequest br = TargetVirtualMachineRepresentation.getInstance().getVirtualMachine()
						.eventRequestManager().createBreakpointRequest(locationOptional.get());
				br.enable();
				wrapper.setBreakpointRequest(br);
				SimpleDebuggerLogger.info("PENDING BREAKPOINT ACTIVATED: type=" + getTypeName(wrapper.getBreakpoint())
						+ ", line=" + getLineNumber(wrapper.getBreakpoint()));
			}
		} catch (VMDisconnectedException e) {
			SimpleDebuggerLogger.info("VM disconnected. Pending breakpoint monitoring stopped.");
		}
	}
	// ======================================================================
	// Helpers
	// ======================================================================

	private void deleteJdiRequest(BreakpointWrapper wrapper) {
		BreakpointRequest br = wrapper.getBreakpointRequest();
		if (br != null) {
			try {
				br.disable();
				TargetVirtualMachineRepresentation.getInstance().getVirtualMachine().eventRequestManager()
						.deleteEventRequest(br);
			} catch (Exception ignored) {
			}
			wrapper.setBreakpointRequest(null);
		}
	}

	private Optional<Location> findLocation(IBreakpoint iBreakpoint) {
		String className = getTypeName(iBreakpoint);
		int line = getLineNumber(iBreakpoint);
		if (className == null || line < 0)
			return Optional.empty();
		List<ReferenceType> classes = TargetVirtualMachineRepresentation.getInstance().getVirtualMachine()
				.classesByName(className);
		SimpleDebuggerLogger.info("FIND LOCATION: class=" + className + ", loaded classes count=" + classes.size());
		if (classes.isEmpty())
			return Optional.empty();
		ReferenceType referenceType = classes.get(0);
		try {
			return referenceType.locationsOfLine(line).stream().findFirst();
		} catch (AbsentInformationException e) {
			return Optional.empty();
		}
	}

	// Marker helpers
	private String getTypeName(IBreakpoint iBreakpoint) {
		try {
			IMarker marker = iBreakpoint.getMarker();
			if (marker != null)
				return marker.getAttribute("org.eclipse.jdt.debug.core.typeName", (String) null);
		} catch (Exception ignored) {
		}
		return null;
	}

	private int getLineNumber(IBreakpoint iBreakpoint) {
		try {
			IMarker marker = iBreakpoint.getMarker();
			if (marker != null)
				return marker.getAttribute(IMarker.LINE_NUMBER, -1);
		} catch (Exception ignored) {
		}
		return -1;
	}
}