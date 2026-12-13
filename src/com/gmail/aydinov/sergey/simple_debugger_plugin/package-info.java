/**
 * Entry point and architectural overview of the Simple Debugger Plugin.
 *
 * <p>
 * Simple Debugger Plugin is an Eclipse plugin for debugging Java applications
 * through the Java Debug Interface (JDI). It provides facilities for examining
 * the runtime state of a target application, including objects, fields, nested
 * object structures, maps, and collections.
 * </p>
 *
 * <h2>Core Architecture</h2>
 *
 * <p>
 * The plugin's debugging architecture is built around three main concepts:
 * Workflow, Debug Session, and Inspection Seance.
 * </p>
 *
 * <h3>Workflow</h3>
 *
 * <p>
 * The Workflow coordinates the overall debugging lifecycle. It launches the
 * target JVM through a JDI Launching Connector, initializes the debugging
 * infrastructure, prepares the initial breakpoint, and processes JDI events.
 * When the target application reaches a breakpoint, the Workflow initiates
 * a Debug Session.
 * </p>
 *
 * <h3>Debug Session</h3>
 *
 * <p>
 * A Debug Session is created when the target application reaches a breakpoint.
 * It provides the context for examining the application's runtime state at
 * that suspension point and coordinates the components involved in this
 * examination.
 * </p>
 *
 * <h3>Inspection Seance</h3>
 *
 * <p>
 * An Inspection Seance is initiated within a Debug Session when the user
 * navigates into an object to examine its internal structure and contents.
 * It is not created automatically whenever a breakpoint is reached; it
 * requires an explicit user action.
 * </p>
 *
 * <h2>Debugging Lifecycle</h2>
 *
 * <ol>
 *   <li>The user initiates the debugging Workflow.</li>
 *   <li>The Workflow launches the target JVM in a suspended state and
 *       initializes the debugging infrastructure.</li>
 *   <li>The Workflow prepares the initial breakpoint in the target
 *       application's {@code main} method.</li>
 *   <li>The Workflow resumes the target JVM after preparing the initial
 *       breakpoint and starts processing JDI events.</li>
 *   <li>When the target application reaches a breakpoint, a Debug Session
 *       is created.</li>
 *   <li>The user can examine the application's runtime state and navigate
 *       through its objects.</li>
 *   <li>When the user navigates into an object to examine its internal
 *       structure, an Inspection Seance is initiated.</li>
 *   <li>If an Inspection Seance was initiated, the user closes the
 *       inspection window to complete it.</li>
 *   <li>The user clicks the Resume button, thereby ending the Debug Session
 *       and causing the target application to resume execution.</li>
 * </ol>
 *
 * <h2>Runtime State Examination</h2>
 *
 * <p>
 * The plugin allows users to examine objects and their relationships,
 * inspect fields, and navigate through nested object structures.
 * Dedicated views provide access to iterable objects, maps, and ordinary
 * objects. Runtime data is examined through JDI while the target application
 * is suspended.
 * </p>
 *
 * @since 1.0
 * @author Sergei Aidinov
 * <p>
 * Email: <a href="mailto:sergey.aydinov@gmail.com">
 * sergey.aydinov@gmail.com</a> <br>
 * LinkedIn: <a href="https://www.linkedin.com/in/sergei-aydinov/">
 * https://www.linkedin.com/in/sergei-aydinov/</a>
 * </p>
 *
 */
package com.gmail.aydinov.sergey.simple_debugger_plugin;