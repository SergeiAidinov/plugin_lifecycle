package com.gmail.aydinov.sergey.simple_debugger_plugin;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Configuration for launching and debugging a Java application. Contains main
 * class, VM options, port, working directory, output folder, and additional
 * classpath entries.
 * <p>
 * Author: Sergei Aidinov <br>
 * Email: <a href="mailto:sergey.aydinov@gmail.com">sergey.aydinov@gmail.com</a>
 * </p>
 *
 * @since 1.0
 */
public class DebugConfiguration {
	private String mainClassName;
	private List<String> virtualMachineOptions;
	private int port;
	private String targetRootPackage; // nullable
	private final Path workingDirectory; // Project root / working directory
	private final Path outputFolder; // Folder with compiled binaries (.class)
	private final List<Path> additionalClasspath; // JAR dependencies

	/**
	 * Constructs a new DebugConfiguration.
	 *
	 * @param mainClass             fully qualified main class name
	 * @param virtualMachineOptions list of VM options
	 * @param port                  debug port
	 * @param workingDirectory      project root or working directory
	 * @param outputFolder          folder with compiled binaries
	 * @param additionalClasspath   list of JAR dependencies
	 */
	public DebugConfiguration(String mainClass, List<String> virtualMachineOptions, int port, Path workingDirectory,
			Path outputFolder, List<Path> additionalClasspath) {
		this.mainClassName = mainClass;
		this.virtualMachineOptions = List.copyOf(virtualMachineOptions);
		this.port = port;
		this.workingDirectory = workingDirectory;
		this.outputFolder = outputFolder;
		this.additionalClasspath = List.copyOf(additionalClasspath);
	}

	/**
	 * Returns the fully qualified name of the application's main class.
	 *
	 * @return the main class name
	 */
	public String getMainClassName() {
		return mainClassName;
	}

	/**
	 * Returns the port used for the debugger connection.
	 *
	 * @return the debugger port
	 */
	public int getPort() {
		return port;
	}

	/**
	 * Returns the root package of the target application.
	 *
	 * @return the target root package, or {@code null} if it has not been set
	 */
	public String getTargetRootPackage() {
		return targetRootPackage;
	}

	/**
	 * Returns the working directory of the target application.
	 *
	 * @return the working directory path
	 */
	public Path getWorkingDirectory() {
		return workingDirectory;
	}

	/**
	 * Returns the folder containing the compiled application classes.
	 *
	 * @return the output folder path
	 */
	public Path getOutputFolder() {
		return outputFolder;
	}

	/**
	 * Returns the additional classpath entries used when launching the target
	 * application.
	 *
	 * @return an unmodifiable list of additional classpath paths
	 */
	public List<Path> getAdditionalClasspath() {
		return additionalClasspath;
	}

	/**
	 * Returns the VM options as a single string.
	 *
	 * @return concatenated VM options
	 */
	public String asVmOptionsString() {
		return String.join(" ", virtualMachineOptions);
	}

	/**
	 * Builds the full classpath including output folder and additional JARs.
	 *
	 * @return classpath string suitable for -cp
	 */
	public String buildClasspathString() {
		List<String> paths = new ArrayList<>();
		paths.add(outputFolder.toString());
		for (Path path : additionalClasspath) {
			paths.add(path.toString());
		}
		return String.join(System.getProperty("path.separator"), paths);
	}

	/**
	 * Pretty-prints the configuration.
	 *
	 * @return formatted configuration string
	 */
	public String prettyPrint() {
		StringBuilder sb = new StringBuilder();
		sb.append("=== DebugConfiguration ===\n");
		sb.append("Main class: ").append(mainClassName).append("\n");
		sb.append("Port: ").append(port).append("\n");
		sb.append("Working directory: ").append(Objects.nonNull(workingDirectory) ? workingDirectory : "null")
				.append("\n");
		sb.append("Output folder: ").append(Objects.nonNull(outputFolder) ? outputFolder : "null").append("\n");
		sb.append("Classpath:\n");
		sb.append("  ").append(Objects.nonNull(outputFolder) ? outputFolder : "").append("\n");
		for (Path jar : additionalClasspath) {
			sb.append("  ").append(jar).append("\n");
		}
		sb.append("VM Options:\n");
		for (String opt : virtualMachineOptions) {
			sb.append("  ").append(opt).append("\n");
		}
		sb.append("===========================\n");
		return sb.toString();
	}

	/**
	 * Returns VM options without JDWP agentlib.
	 *
	 * @return VM options string without JDWP
	 */
	public String getvirtualMachineOptionsStringWithoutJDWP() {
		return virtualMachineOptions.stream().filter(opt -> !opt.contains("-agentlib:jdwp"))
				.collect(Collectors.joining(" "));
	}

	/**
	 * Replaces the current VM options with the specified options.
	 *
	 * @param options the new VM options
	 */
	public void setvirtualMachineOptions(String[] options) {
		this.virtualMachineOptions = List.of(options);
	}

	/**
	 * Sets the port used for the debugger connection.
	 *
	 * @param port the debugger port
	 */
	public void setPort(int port) {
		this.port = port;
	}

	/**
	 * Sets the root package of the target application.
	 *
	 * @param targetRootPackage the target application's root package
	 */
	public void setTargetRootPackage(String targetRootPackage) {
		this.targetRootPackage = targetRootPackage;
	}

	/**
	 * Sets the fully qualified name of the application's main class.
	 *
	 * @param mainClassName the main class name
	 */
	public void setMainClassName(String mainClassName) {
		this.mainClassName = mainClassName;
	}
}