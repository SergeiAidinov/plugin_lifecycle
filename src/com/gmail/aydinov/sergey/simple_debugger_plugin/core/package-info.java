/**
 * Provides the core components responsible for coordinating the debugging
 * workflow, handling debugger events, managing debugger state, and
 * interacting with the Eclipse debugging environment.
 * <p>
 * The package contains the following components:
 * </p>
 * <ul>
 *   <li>{@link SimpleDebuggerWorkFlow} coordinates the debugging lifecycle,
 *       launches the target JVM, processes JDI events, and initiates
 *       Debug Sessions when breakpoints are reached.</li>
 *   <li>{@link DebugSessionImpl} manages a Debug Session, handles user
 *       interactions, and coordinates runtime state examination.</li>
 *   <li>{@link DebuggerContext} maintains the current debugger state,
 *       provides thread-safe status access, and generates Inspection
 *       Seance identifiers.</li>
 *   <li>{@link BreakePointListener} listens for Eclipse breakpoint events,
 *       enables newly added breakpoints, forwards breakpoint additions
 *       and removals to the registered subscriber, and logs these events.</li>
 *   <li>{@link CurrentLineHighlighterImpl} highlights the source code
 *       location corresponding to the current execution point in the
 *       Eclipse editor.</li>
 *   <li>{@link ConsoleWriter} reads process output streams and forwards
 *       their contents to the plugin's console.</li>
 * </ul>
 * <p>
 * Together, these components provide the infrastructure required to
 * launch and monitor the target application, respond to breakpoints,
 * coordinate debugging activities, and present relevant information
 * to the user.
 * </p>
 * <p>
 * Author: Sergei Aidinov <br>
 * Email: <a href="mailto:sergey.aydinov@gmail.com">
 * sergey.aydinov@gmail.com</a> <br>
 * LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 * https://www.linkedin.com/in/sergei-aidinov/</a>
 * </p>
 * @author Sergei Aidinov
 * @since 1.0
 */
package com.gmail.aydinov.sergey.simple_debugger_plugin.core;