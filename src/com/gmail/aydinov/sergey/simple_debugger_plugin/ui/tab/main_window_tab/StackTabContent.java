
package com.gmail.aydinov.sergey.simple_debugger_plugin.ui.tab.main_window_tab;

import java.util.List;
import java.util.Objects;

import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Table;
import org.eclipse.swt.widgets.TableColumn;
import org.eclipse.swt.widgets.TableItem;

import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.MethodCallInStackDTO;

/**
 * Provides the Stack tab in the main debugger window.
 * <p>
 * This component displays the current call stack in a table. Each row
 * represents a stack frame and contains the corresponding class and method
 * names, as well as source information.
 * </p>
 * <p>
 * The displayed stack frames can be updated using data supplied by the
 * debugger backend.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public class StackTabContent {
	/** Root composite for this tab */
	private final Composite root;
	/** Table displaying the call stack */
	private final Table table;

	/**
	 * Creates the Stack tab inside the specified parent composite.
	 * <p>
	 * Initializes the root composite and the table with columns for stack
	 * frames and their source information.
	 * </p>
	 *
	 * @param parent the parent composite that hosts this tab
	 */
	public StackTabContent(Composite parent) {
		root = new Composite(parent, SWT.NONE);
		root.setLayout(new FillLayout());
		table = new Table(root, SWT.BORDER | SWT.FULL_SELECTION);
		table.setHeaderVisible(true);
		table.setLinesVisible(true);
		TableColumn frameCol = new TableColumn(table, SWT.LEFT);
		frameCol.setText("Stack Frame");
		frameCol.setWidth(400);
		TableColumn sourceCol = new TableColumn(table, SWT.LEFT);
		sourceCol.setText("Source");
		sourceCol.setWidth(200);
	}

	/**
	 * Returns the root composite containing this tab's user interface.
	 *
	 * @return the root composite
	 */
	public Composite getControl() {
		return root;
	}

	/**
	 * Updates the call stack displayed in the table.
	 * <p>
	 * Replaces the existing table contents with the supplied stack frames.
	 * Each frame is represented by its class name, method name, and source
	 * information. Does nothing if the table has been disposed or the
	 * supplied list is {@code null}.
	 * </p>
	 *
	 * @param stackFrames the list of stack frames to display
	 */
	public void updateStack(List<MethodCallInStackDTO> stackFrames) {
		if (table.isDisposed() || Objects.isNull(stackFrames))
			return;
		table.removeAll();
		for (MethodCallInStackDTO frame : stackFrames) {
			TableItem item = new TableItem(table, SWT.NONE);
			item.setText(
					new String[] {
							Objects.toString(frame.getClassName(), "") + "."
									+ Objects.toString(frame.getMethodName(), "") + "()",
							Objects.toString(frame.getSourceInfo(), "") });
		}
	}
}
