package com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Defines the common contract for data providers responsible for retrieving
 * information from the target application through the Java Debug Interface
 * (JDI).
 * <p>
 * Provides access to the identifier of the data provider holder associated with
 * a particular data provider.
 * </p>
 * <p>
 * Also provides a shared synchronization mechanism for coordinating JDI access
 * throughout the entire debugger. This mechanism ensures that concurrent
 * requests issued by different data providers do not access JDI simultaneously,
 * helping to prevent interference between requests and preserve the stability
 * of the target JVM.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public interface DataProvider {
	long getDataProviderHolderId();

	/**
	 * A shared, fair, reentrant lock that synchronizes access to the Java Debug
	 * Interface (JDI) throughout the entire debugger.
	 * <p>
	 * All data providers use this single lock to coordinate their interactions with
	 * JDI. This is necessary because multiple data providers may execute requests
	 * concurrently in different threads. Allowing these requests to access JDI
	 * simultaneously could interfere with each other and compromise the stability
	 * of the target JVM.
	 * </p>
	 * <p>
	 * Acquiring this lock ensures that only one thread at a time can perform
	 * operations protected by it, regardless of which data provider initiates the
	 * request. Consequently, JDI access is serialized across the debugger.
	 * </p>
	 * <p>
	 * The lock uses a fair acquisition policy, granting access to waiting threads
	 * approximately in the order in which they requested it. Its reentrant nature
	 * allows a thread holding the lock to acquire it again without blocking itself.
	 * </p>
	 * <p>
	 * The lock must be released after the protected JDI operations have completed.
	 * Implementations should use a {@code finally} block to ensure that the lock is
	 * released even if an exception occurs.
	 * </p>
	 */
	public static ReentrantLock jdiAccessLock = new ReentrantLock(true);
}
