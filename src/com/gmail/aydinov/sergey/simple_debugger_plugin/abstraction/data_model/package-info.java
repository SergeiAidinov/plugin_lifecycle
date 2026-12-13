/**
 * Provides the data model for representing the state of the target
 * application when execution is suspended at a breakpoint.
 * <p>
 * The package contains the following components:
 * </p>
 * <ul>
 *   <li>{@link TargetApplicationRepresentation} creates and maintains
 *       a snapshot of the target application's state at a breakpoint.
 *       It identifies loaded classes belonging to the configured target
 *       package, creates their top-level representations, and collects
 *       information about class members and local variables.</li>
 *   <li>{@link TargetApplicationElementsLoader} populates the snapshot
 *       with subordinate elements, including methods, fields, and nested
 *       object fields. It controls the depth of recursive expansion and
 *       supports collection expansion.</li>
 * </ul>
 * <p>
 * This package provides the data model for capturing the target
 * application's state at a breakpoint. The data model used during
 * an Inspection Seance is defined separately.
 * </p>
 *
 * @author Sergei Aidinov
 * Email: <a href="mailto:sergey.aydinov@gmail.com">
 * sergey.aydinov@gmail.com</a> <br>
 * LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 * https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
package com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.data_model;