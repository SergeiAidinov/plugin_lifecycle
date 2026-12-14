/**
 * Defines interfaces for data providers responsible for retrieving
 * information from the target application through the Java Debug Interface
 * (JDI).
 * <p>
 * The package establishes a common contract for data providers and provides
 * specialized interfaces for different data retrieval strategies:
 * </p>
 * <ul>
 * <li>{@link com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.PageableDataProvider}
 * handles requests for data pages;</li>
 * <li>{@link com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.SimpleDataProvider}
 * handles requests for individual elements;</li>
 * <li>{@link com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.TerminableDataProvider}
 * extends pageable data retrieval with the ability to terminate an ongoing
 * request.</li>
 * </ul>
 * <p>
 * The package also provides a shared, fair, reentrant lock for synchronizing
 * JDI access throughout the entire debugger. This prevents concurrent
 * data retrieval operations from interfering with one another and helps
 * preserve the stability of the target JVM.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
package com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider;