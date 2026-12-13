
/**
 * Provides data providers for retrieving and presenting elements of the
 * target application.
 * <p>
 * The package contains providers for the following types of data:
 * </p>
 * <ul>
 *   <li>{@link IterableDataProvider} retrieves elements of an {@link Iterable}
 *       object in pages.</li>
 *   <li>{@link MapDataProvider} retrieves entries of a {@link java.util.Map}
 *       object in pages.</li>
 *   <li>{@link UserObjectAtBreakpointDataProvider} builds a representation
 *       of an object using the target application snapshot captured at
 *       a breakpoint.</li>
 *   <li>{@link UserObjectInspectionDataProvider} builds a representation
 *       of an object during an Inspection Seance by resolving its JDI
 *       object reference.</li>
 * </ul>
 *
 * @author Sergei Aidinov
 * @author <a href="https://am.linkedin.com/in/sergei-aidinov">LinkedIn</a>
 * @see <a href="mailto:sergey.aydinov@gmail.com">sergey.aydinov@gmail.com</a>
 * @since 2.0
 */
package com.gmail.aydinov.sergey.simple_debugger_plugin.core.data_provider;
