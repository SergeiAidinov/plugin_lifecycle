package com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider;

import java.util.concurrent.locks.ReentrantLock;

/**
 * Defines the common contract for data providers responsible for retrieving
 * information from the target application through the Java Debug Interface
 * (JDI).
 *
 * <p>
 * Provides access to the identifier of the data provider holder associated with
 * a particular data provider.
 * </p>
 *
 * <p>
 * Also provides a shared synchronization mechanism that can be used to
 * coordinate JDI operations across components of the debugger. Only operations
 * that explicitly acquire this lock are protected by it. It does not guarantee
 * that all JDI access throughout the debugger is synchronized.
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
	 * A shared, fair, reentrant lock available for coordinating access to the Java
	 * Debug Interface (JDI).
	 *
	 * <p>
	 * Components that explicitly acquire this lock can use it to prevent concurrent
	 * execution of the JDI operations protected by the same lock. The lock protects
	 * only operations performed while it is held. Components that do not acquire it
	 * are not covered by this synchronization mechanism.
	 * </p>
	 *
	 * <p>
	 * The lock uses a fair acquisition policy, granting access to waiting threads
	 * approximately in the order in which they requested it. Its reentrant nature
	 * allows a thread holding the lock to acquire it again without blocking itself.
	 * </p>
	 *
	 * <p>
	 * The lock must be released after the protected JDI operations have completed.
	 * Implementations should use a {@code finally} block to ensure that the lock is
	 * released even if an exception occurs.
	 * </p>
	 */
	public static ReentrantLock jdiAccessLock = new ReentrantLock(true);
}