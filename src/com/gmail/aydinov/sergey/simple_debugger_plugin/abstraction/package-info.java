/**
 * Provides abstractions for representing elements of the target application,
 * accessing the target virtual machine, and managing breakpoints.
 * <p>
 * The package contains the following components:
 * </p>
 * <ul>
 *   <li>{@link AbstractElementRepresentation} defines the common structure
 *       for representing elements of the target application, including
 *       their identifiers, parent relationships, and hierarchy levels.</li>
 *   <li>{@link UniversalElementRepresentation} provides a unified
 *       representation of different application elements, such as classes,
 *       interfaces, fields, methods, method parameters, local variables,
 *       and collection elements. It also stores information about element
 *       values, types, and object references.</li>
 *   <li>{@link ElementReference} represents a reference to an existing
 *       element representation, allowing relationships between elements
 *       to be maintained without duplicating their representations.</li>
 *   <li>{@link TargetVirtualMachineRepresentation} provides access to
 *       the target virtual machine through the Java Debug Interface (JDI),
 *       together with its connection parameters.</li>
 *   <li>{@link TargetApplicationBreakpointRepresentation} manages
 *       breakpoints in the target application, synchronizing Eclipse
 *       breakpoints with JDI breakpoint requests and handling breakpoints
 *       in classes that have not yet been loaded.</li>
 *   <li>{@link BreakpointSubscriber} defines the interface for receiving
 *       breakpoint addition, removal, and change notifications.</li>
 *   <li>{@link BreakpointWrapper} associates an Eclipse breakpoint with
 *       its corresponding JDI breakpoint request and source location
 *       information.</li>
 * </ul>
 * <p>
 * Together, these components provide the abstraction layer between the
 * debugger and the target application, representing application elements,
 * exposing the target virtual machine, and maintaining breakpoint
 * synchronization between Eclipse and JDI.
 * </p>
 *
 * @author Sergei Aidinov
 * Email: <a href="mailto:sergey.aydinov@gmail.com">
 * sergey.aydinov@gmail.com</a> <br>
 * LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 * https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
package com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction;