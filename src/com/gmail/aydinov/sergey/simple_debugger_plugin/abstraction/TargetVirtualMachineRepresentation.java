package com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction;

import com.sun.jdi.VirtualMachine;
import java.util.Objects;

/**
 * Provides singleton access to the target virtual machine being debugged.
 * <p>
 * The representation stores the connection host and port, together with the JDI
 * {@link VirtualMachine} instance used to interact with the target application.
 * </p>
 * <p>
 * The singleton is initialized once through
 * {@link #getInstanceFor(String, Integer, VirtualMachine)} and cannot be
 * recreated. Subsequent access is provided through {@link #getInstance()}.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public class TargetVirtualMachineRepresentation {
	private static TargetVirtualMachineRepresentation instance;
	private final String host;
	private final Integer port;
	private final VirtualMachine virtualMachine;

	/**
	 * Initializes the target virtual machine representation.
	 *
	 * @param host           the host used to connect to the target virtual machine
	 * @param port           the port used to connect to the target virtual machine
	 * @param virtualMachine the JDI virtual machine instance
	 * @throws NullPointerException if {@code virtualMachine} is {@code null}
	 */
	private TargetVirtualMachineRepresentation(String host, Integer port, VirtualMachine virtualMachine) {
		Objects.requireNonNull(virtualMachine, "VirtualMachine must not be null");
		this.host = host;
		this.port = port;
		this.virtualMachine = virtualMachine;
	}

	/**
	 * Creates and returns the singleton instance with the specified connection
	 * parameters and JDI virtual machine.
	 *
	 * @param host           the target virtual machine host
	 * @param port           the target virtual machine port
	 * @param virtualMachine the JDI virtual machine instance
	 * @return the newly created singleton instance
	 * @throws IllegalStateException if the singleton has already been created
	 * @throws NullPointerException  if {@code virtualMachine} is {@code null}
	 */
	public static synchronized TargetVirtualMachineRepresentation getInstanceFor(String host, Integer port,
			VirtualMachine virtualMachine) {
		if (instance != null) {
			throw new IllegalStateException("TargetVirtualMachineRepresentation has already been created!");
		}
		instance = new TargetVirtualMachineRepresentation(host, port, virtualMachine);
		return instance;
	}

	/**
	 * Returns the previously initialized singleton instance.
	 *
	 * @return the singleton instance
	 * @throws IllegalStateException if the singleton has not been created yet
	 */
	public static TargetVirtualMachineRepresentation getInstance() {
		if (instance == null) {
			throw new IllegalStateException(
					"TargetVirtualMachineRepresentation has not been created yet. Call getInstanceFor(...) first!");
		}
		return instance;
	}

	public String getHost() {
		return host;
	}

	public Integer getPort() {
		return port;
	}

	public VirtualMachine getVirtualMachine() {
		return virtualMachine;
	}
}