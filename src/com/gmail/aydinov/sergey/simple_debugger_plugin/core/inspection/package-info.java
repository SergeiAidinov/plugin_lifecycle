/**
 * Provides the infrastructure for managing Inspection Seances in the Simple
 * Debugger Plugin.
 * <p>
 * The package contains components responsible for initiating and managing the
 * lifecycle of an Inspection Seance, processing its UI events in a dedicated
 * thread, maintaining inspection-specific context and cached data, and tracking
 * navigation history.
 * </p>
 * <p>
 * It also provides implementations of data provider holders that coordinate
 * event delivery and data provider execution during object inspection. Pageable
 * data providers are managed through dedicated worker threads, while simple
 * data providers are invoked directly.
 * </p>
 * <p>
 * The inspection infrastructure operates in the context of a Debug Session
 * while maintaining its own cache and navigation state.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
package com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection;