package com.gmail.aydinov.sergey.simple_debugger_plugin.ui.window;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.*;

import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes.SimpleDebuggerEventType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.SimpleDebuggerEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.UiEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;

/**
 * Displays a loading window while debugger data is being processed.
 * <p>
 * The window presents a loading message and provides a button that allows the
 * user to cancel the loading operation. Cancellation is communicated through a
 * UI event associated with the specified data provider holder.
 * </p>
 * <p>
 * UI updates and window operations are scheduled asynchronously on the SWT
 * display thread.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class LoadingWindow {
	private final Display display;
	private final Shell shell;
	private final Label messageLabel;
	private final Button cancelButton;
	private final UiEventCollector uiEventCollector = SimpleDebuggerEventCollector.instance();

	/**
	 * Creates a loading window associated with the specified data provider holder.
	 * <p>
	 * The window contains a loading message and a cancellation button. Selecting
	 * the button publishes a {@code USER_CANCELLED_LOADING} event for the specified
	 * holder.
	 * </p>
	 *
	 * @param dataProviderHolderId the identifier of the data provider holder
	 *                             associated with this loading window
	 */
	public LoadingWindow(long dataProviderHolderId) {
		this.display = Display.getDefault();
		// A full-fledged window with a frame, just like in Eclipse
		shell = new Shell(display.getActiveShell(), SWT.SHELL_TRIM);
		shell.setText("Loading");
		shell.setLayout(new GridLayout(1, false));
		shell.setSize(350, 140);
		GridData labelData = new GridData(SWT.FILL, SWT.CENTER, true, false);
		labelData.widthHint = 320;
		messageLabel = new Label(shell, SWT.WRAP);
		messageLabel.setLayoutData(labelData);
		messageLabel.setText("Loading...");
		cancelButton = new Button(shell, SWT.PUSH);
		cancelButton.setText("Cancel loading");
		cancelButton.setLayoutData(new GridData(SWT.CENTER, SWT.CENTER, true, false));
		cancelButton.addListener(SWT.Selection, e -> {
			uiEventCollector.collectUiEvent(
					new UIEvent<>(SimpleDebuggerEventType.USER_CANCELLED_LOADING, dataProviderHolderId));
			close();
		});
		shell.addListener(SWT.Close, e -> {
			e.doit = false;
		});
	}

	/**
	 * Updates the loading message displayed in the window.
	 * <p>
	 * The update is scheduled asynchronously on the SWT display thread. If the
	 * window has already been disposed, no update is performed.
	 * </p>
	 *
	 * @param message the new loading message
	 */
	public void setMessage(String message) {
		display.asyncExec(() -> {
			if (!shell.isDisposed()) {
				messageLabel.setText(message);
				shell.pack();
				shell.layout();
			}
		});
	}

	/**
	 * Opens the loading window.
	 * <p>
	 * The operation is scheduled asynchronously on the SWT display thread. The
	 * window is activated after opening.
	 * </p>
	 */
	public void show() {
		display.asyncExec(() -> {
			if (!shell.isDisposed()) {
				shell.open();
				shell.layout();
				shell.setActive(); // Important for Eclipse-like behavior
			}
		});
	}

	/**
	 * Closes the loading window by disposing its shell.
	 * <p>
	 * The operation is scheduled asynchronously on the SWT display thread. If the
	 * shell has already been disposed, no action is performed.
	 * </p>
	 */
	public void close() {
		display.asyncExec(() -> {
			if (!shell.isDisposed()) {
				shell.dispose();
			}
		});
	}

	/**
	 * Returns the SWT shell associated with this loading window.
	 *
	 * @return the loading window's shell
	 */
	public Shell getShell() {
		return shell;
	}
}
