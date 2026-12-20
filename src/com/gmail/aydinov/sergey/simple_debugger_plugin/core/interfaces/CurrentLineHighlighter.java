package com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces;

import org.eclipse.ui.texteditor.ITextEditor;

import com.sun.jdi.Location;

/**
 * Defines operations for highlighting the source line corresponding to the
 * current execution location in an Eclipse text editor.
 *
 * <p>
 * Implementations can highlight a line in an existing text editor, locate and
 * highlight the source line associated with a JDI location, and remove the
 * current execution-line highlight.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public interface CurrentLineHighlighter {
	/**
	 * Highlights the specified zero-based line in the given Eclipse text editor.
	 *
	 * @param editor     the text editor in which the line should be highlighted
	 * @param lineNumber the zero-based line number to highlight
	 */
	void highlight(ITextEditor editor, int lineNumber);

	/**
	 * Removes the current execution-line highlight from the given text editor.
	 *
	 * @param editor the text editor from which the highlight should be removed
	 */
	void clearHighlight(ITextEditor editor);

	/**
	 * Locates the source file associated with the specified JDI location and
	 * highlights the corresponding execution line.
	 *
	 * @param location the JDI location identifying the source line to highlight
	 */
	void highlight(Location location);
}
