package com.gmail.aydinov.sergey.simple_debugger_plugin.ui.window;

import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import org.eclipse.swt.graphics.Image;
import org.eclipse.swt.widgets.Display;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.DebuggerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.DebuggerContext.SimpleDebuggerStatus;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.TripletDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes.SimpleDebuggerEventType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.SimpleDebuggerEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.debug_event.AbstractDebugEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.logging.SimpleDebuggerLogger;

/**
 * Manages debugger windows, UI resources, and debug event distribution.
 * <p>
 * This class provides a singleton instance responsible for loading and storing
 * UI icons, running a background event-dispatching thread, and forwarding
 * debugger events to the appropriate windows.
 * </p>
 * <p>
 * During a Debug Session, events are forwarded to the main debugger window.
 * During an Inspection Seance, events are forwarded to the universal inspector
 * window. Both windows are closed when the debugger reaches a terminal state.
 * </p>
 * <p>
 * This class extends the window management functionality introduced in the
 * first version of the plugin.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public class SimpleDebugerWindowsManager implements Runnable {
	private static SimpleDebugerWindowsManager INSTANCE;
	private MainWindow mainWindow;
	private UniversalInspectorWindow universalInspectorWindow;
	/** Minimal resource source: a map of images */
	public final Map<String, PairDTO<Image, String>> icons;

	private SimpleDebugerWindowsManager() {
		Map<String, PairDTO<Image, String>> iconsTemp = new HashMap<>();
		List<TripletDTO<String, String, String>> namesAndPaths = List.of(
				TripletDTO.of("interface", "/icons/interface.png", "interface"),
				TripletDTO.of("class", "/icons/class.png", "class"), TripletDTO.of("enum", "/icons/enum.png", "enum"),
				TripletDTO.of("fieldIcon", "/icons/field.png", "non-static field"),
				TripletDTO.of("debugger", "/icons/icon.png", "debugger_icon"),
				TripletDTO.of("inspection_seance", "/icons/inspection_icon.png", "inspection_seance_icon"),
				TripletDTO.of("inspectIcon", "/icons/inspect.png", null),
				TripletDTO.of("method", "/icons/method.png", "non-static method"),
				TripletDTO.of("static_field", "/icons/static_field.png", "static field"),
				TripletDTO.of("static_method", "/icons/static_method.png", "static method"),
				TripletDTO.of("lens", "/icons/lens.png", "inspect collection"),
				TripletDTO.of("unknown", "/icons/unknown.png", "unknown element"),
				TripletDTO.of("variableIcon", "/icons/variable.png", "local variable"));
		namesAndPaths.forEach(p -> iconsTemp.put(p.getFirst(), PairDTO.of(loadIcon(p.getSecond()), p.getThird())));
		icons = Map.copyOf(iconsTemp);
	}

	/**
	 * Returns the singleton instance of the window manager.
	 * <p>
	 * If the instance does not exist, it is created and a daemon thread is started
	 * to process debugger events.
	 * </p>
	 *
	 * @return the singleton window manager instance
	 */
	public static synchronized SimpleDebugerWindowsManager instance() {
		if (Objects.isNull(INSTANCE)) {
			INSTANCE = new SimpleDebugerWindowsManager();
			Thread debugWindowsmanagerThread = new Thread(INSTANCE);
			debugWindowsmanagerThread.setDaemon(true);
			debugWindowsmanagerThread.start();
		}
		return INSTANCE;
	}

	/**
	 * Starts the debugger event-dispatching process.
	 * <p>
	 * This method delegates event processing to {@link #dispatchEventToWindow()}.
	 * </p>
	 */
	@Override
	public void run() {
		dispatchEventToWindow();
	}

	/**
	 * Loads an image once and stores it in the map.
	 */
	public Image loadIcon(String path) {
		Image image = null;
		try (InputStream is = getClass().getResourceAsStream(path)) {
			if (is != null) {
				image = new Image(Display.getDefault(), is);
			} else {
				SimpleDebuggerLogger.warn("Icon not found: " + path);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return image;
	}

	/**
	 * Continuously processes debug events from the global event queue. This method
	 * blocks when no events are available and will only stop if the thread is
	 * interrupted.
	 */
	private void dispatchEventToWindow() {
		Display display = Display.getDefault();
		while (!DebuggerContext.context().isInTerminalState()) {
			AtomicReference<AbstractDebugEvent> eventReference = new AtomicReference<AbstractDebugEvent>();
			try {
				eventReference.set(SimpleDebuggerEventCollector.instance().takeDebugEvent());
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
			if (eventReference.get() == null)
				continue;
			SimpleDebuggerLogger.info("SimpleDebugEvent: " + eventReference.get());
			if (eventReference.get().getType().equals(SimpleDebuggerEventType.SET_RESUME_BUTTON_STATE)) {
				mainWindow.handleDebugEvent(eventReference.get());
				continue;
			}
			if (eventReference.get().getType().equals(SimpleDebuggerEventType.REFRESH_CONSOLE)) {
				mainWindow.handleDebugEvent(eventReference.get());
				continue;
			}
			if (DebuggerContext.context().getStatus().equals(SimpleDebuggerStatus.DEBUG_SESSION_RUNNING)) {
				mainWindow.handleDebugEvent(eventReference.get());
			} else if (DebuggerContext.context().getStatus().equals(SimpleDebuggerStatus.INSPECTION_SEANCE_RUNNING)) {
				display.asyncExec(() -> {
					// Create a new window only if one does not already exist.
					if (universalInspectorWindow == null || universalInspectorWindow.getShell().isDisposed()) {
						universalInspectorWindow = UniversalInspectorWindow.getInstance();
						universalInspectorWindow.open();
					}
					universalInspectorWindow.handleDebugEvent(eventReference.get());
				});
			}
		}
		if (Objects.nonNull(universalInspectorWindow))
			universalInspectorWindow.close();
		if (Objects.nonNull(mainWindow))
			mainWindow.close();
	}

	/**
	 * Returns the main debugger window or creates it if necessary.
	 * <p>
	 * If the debugger is already in a terminal state, no window is created and
	 * {@code null} is returned.
	 * </p>
	 *
	 * @return the main debugger window, or {@code null} if the debugger is in a
	 *         terminal state
	 */
	public synchronized MainWindow getOrCreateMainWindow() {
		if (DebuggerContext.context().isInTerminalState())
			return null;
		this.mainWindow = MainWindow.getOrCreateMainWindow();
		return this.mainWindow;
	}
}