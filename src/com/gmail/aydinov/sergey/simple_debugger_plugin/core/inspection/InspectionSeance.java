package com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.DebuggerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.InspectionSeanceCache;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.holder.DataProviderHolder;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.holder.PageableDataProviderHolder;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes.SimpleDebuggerEventType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.DebugEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.SimpleDebuggerEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.UiEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.debug_event.DebugEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.logging.SimpleDebuggerLogger;
import com.sun.jdi.StackFrame;
import com.sun.jdi.event.BreakpointEvent;

/**
 * Manages the lifecycle of an Inspection Seance.
 * <p>
 * An Inspection Seance is started through
 * {@link #startInspectionSeanceForAnchorElement(AbstractUIEvent, StackFrame, BreakpointEvent)}.
 * The method prevents concurrent Inspection Seances from being started.
 * </p>
 * <p>
 * The seance processes UI events in a dedicated thread. Its processing
 * procedure first handles the initial UI event that triggered the inspection,
 * then continuously retrieves subsequent events from the UI event collector.
 * Only events associated with the Inspection Seance are processed; other events
 * are intentionally ignored.
 * </p>
 * <p>
 * The calling thread waits for the inspection thread to finish. When the
 * Inspection Seance is closed, the class restores the resume button state,
 * stops active pageable data providers, clears the inspection cache, and
 * releases the execution lock to allow another Inspection Seance to start.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class InspectionSeance {
	private final StackFrame currentFrame;
	private final BreakpointEvent breakpointEvent;
	private final AbstractUIEvent initialSimpleDebuggerUIEvent;
	private final UiEventCollector uiEventCollector = SimpleDebuggerEventCollector.instance();
	private final DebugEventCollector debugEventCollector = SimpleDebuggerEventCollector.instance();
	private boolean initialEventHandled = false;
	private final InspectionSeanceCache inspectionSeanceCache = new InspectionSeanceCacheImpl();
	private static final AtomicBoolean alreadyStarted = new AtomicBoolean(false);

	private InspectionSeance(AbstractUIEvent abstractSimpleDebuggerUIEvent, StackFrame currentFrame,
			BreakpointEvent breakpointEvent) {
		this.currentFrame = currentFrame;
		this.breakpointEvent = breakpointEvent;
		this.initialSimpleDebuggerUIEvent = abstractSimpleDebuggerUIEvent;
		if (Objects.isNull(initialSimpleDebuggerUIEvent))
			return;
		DebuggerContext.context().defineInspectionSeanceId();
		startInspectionProcedure();
	}

	/**
	 * Starts an Inspection Seance for the specified anchor element.
	 * <p>
	 * Only one Inspection Seance can be active at a time. If another seance has
	 * already been started, the method returns immediately without creating a new
	 * instance.
	 * </p>
	 *
	 * @param abstractSimpleDebuggerUIEvent the initial UI event that triggers the
	 *                                      Inspection Seance
	 * @param currentFrame                  the stack frame associated with the
	 *                                      current breakpoint
	 * @param breakpointEvent               the breakpoint event associated with the
	 *                                      inspection
	 * @return {@code true} if the Inspection Seance was started; {@code false} if
	 *         another seance was already started
	 */
	public static boolean startInspectionSeanceForAnchorElement(AbstractUIEvent abstractSimpleDebuggerUIEvent,
			StackFrame currentFrame, BreakpointEvent breakpointEvent) {
		if (!alreadyStarted.compareAndSet(false, true))
			return false;
		new InspectionSeance(abstractSimpleDebuggerUIEvent, currentFrame, breakpointEvent);
		return true;
	}

	/**
	 * Runs the inspection procedure in a dedicated thread and waits for it to
	 * complete.
	 * <p>
	 * After the inspection thread terminates, restores the resume button state,
	 * stops active pageable data providers, clears the inspection cache and
	 * breadcrumb history, and allows a new Inspection Seance to be started.
	 * </p>
	 */
	private void startInspectionProcedure() {
		InspectionProcedure inspectionProcedure = new InspectionProcedure();
		Thread inspectionThread = new Thread(inspectionProcedure);
		try {
			inspectionThread.start();
			inspectionThread.join();
		} catch (InterruptedException e) {
			SimpleDebuggerLogger.error(e.getMessage(), e);
		} finally {
			debugEventCollector
					.collectDebugEvent(new DebugEvent<Boolean>(SimpleDebuggerEventType.SET_RESUME_BUTTON_STATE, true));
			for (DataProviderHolder dataProviderHolder : inspectionSeanceCache.getDataProviderHolders().values()) {
				if (dataProviderHolder instanceof PageableDataProviderHolder stoppableDataProviderHolder)
					stoppableDataProviderHolder.stopDataProvider();
			}
			inspectionSeanceCache.getDataProviderHolders().clear();
			inspectionSeanceCache.getBreadcrumbs().clear();
			alreadyStarted.set(false);
		}
	}

	private class InspectionProcedure implements Runnable {
		@Override
		public void run() {
			inspectionProcedure();
		}

		private boolean inspectionProcedure() {
			debugEventCollector
					.collectDebugEvent(new DebugEvent<Boolean>(SimpleDebuggerEventType.SET_RESUME_BUTTON_STATE, false));
			while (true) {
				AbstractUIEvent uiEvent = null;
				if (initialEventHandled) {
					try {
						uiEvent = uiEventCollector.takeUiEvent();
					} catch (InterruptedException e) {
					}
				} else {
					uiEvent = initialSimpleDebuggerUIEvent;
					initialEventHandled = true;
				}
				if (Objects.isNull(uiEvent))
					continue;
				if (!SimpleDebuggerEventTypes.isInspectionEvent(uiEvent.getType())) {
					ignoreEvent(uiEvent);
					continue;
				}
				if (uiEvent.getType().equals(SimpleDebuggerEventType.USER_CLOSED_INSPECTION_SEANCE))
					break;
				HandlerContext context = new InspectionHandlerContext(currentFrame, breakpointEvent,
						inspectionSeanceCache);
				UIEventHandler handler = uiEvent.getType().getUiEventHandler();
				handler.handle(context, uiEvent);
			}
			return true;
		}

		private void ignoreEvent(AbstractUIEvent debugEvent) {
			SimpleDebuggerLogger.info("Intentionally ignored: " + debugEvent);
		}
	}
}
