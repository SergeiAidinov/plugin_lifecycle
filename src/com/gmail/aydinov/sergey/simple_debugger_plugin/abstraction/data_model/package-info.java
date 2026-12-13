/**
 * Provides the data model and loading mechanisms for capturing the state
 * of the target application when execution is suspended at a breakpoint.
 * <p>
 * The package contains the following components:
 * </p>
 * <ul>
 *   <li>{@link TargetApplicationRepresentation} manages the target
 *       application snapshot, including top-level elements, subordinate
 *       elements, and local variables.</li>
 *   <li>{@link TargetApplicationElementsLoader} populates the snapshot
 *       with subordinate elements by inspecting methods and fields,
 *       recursively expanding nested object fields, and collecting
 *       information about arrays, collections, and maps.</li>
 * </ul>
 * <p>
 * The data model used during an Inspection Seance is defined separately.
 * </p>
 *
 * @author Sergei Aidinov
 * Email: <a href="mailto:sergey.aydinov@gmail.com">
 * sergey.aydinov@gmail.com</a> <br>
 * LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 * https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
package com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.data_model;