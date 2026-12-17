package com.gmail.aydinov.sergey.simple_debugger_plugin.ui.tab.main_window_tab;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Text;

/**
 * Provides the console content displayed in the debugger window.
 * <p>
 * This component displays text output in a read-only SWT text control and
 * provides operations for appending lines and clearing the console contents.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public class ConsoleContentTab {
	private final Text consoleText;

	/**
	 * Creates the console content inside the specified parent composite.
	 *
	 * @param parent the parent composite in which the console text control will be
	 *               created
	 */
	public ConsoleContentTab(Composite parent) {
		consoleText = new Text(parent, SWT.MULTI | SWT.V_SCROLL | SWT.H_SCROLL | SWT.READ_ONLY);
		consoleText.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
	}

	/**
	 * Returns the SWT text control used to display console output.
	 *
	 * @return the text control representing the console
	 */
	public Text getControl() {
		return consoleText;
	}

	/**
	 * Appends a line of text to the console, followed by a newline character.
	 * <p>
	 * Does nothing if the underlying text control has already been disposed.
	 * </p>
	 *
	 * @param line the text to append
	 */
	public void appendLine(String line) {
		if (consoleText.isDisposed())
			return;
		consoleText.append(line + "\n");
	}

	/**
	 * Clears all text from the console.
	 * <p>
	 * Does nothing if the underlying text control has already been disposed.
	 * </p>
	 */
	public void clear() {
		if (consoleText.isDisposed())
			return;
		consoleText.setText("");
	}
}
