package com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection;

import java.util.Objects;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.DebuggerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.holder.PageableDataProviderHolder;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.PageableDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.TerminableDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.AbstractSimpleDebuggerEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;

/**
 * Provides a holder for a {@link PageableDataProvider} and manages its
 * execution in a dedicated thread.
 * <p>
 * The holder maintains a blocking queue of events intended for the data
 * provider. Events submitted through
 * {@link #handleEvent(AbstractSimpleDebuggerEvent)} are queued and processed
 * sequentially by the holder's worker thread.
 * </p>
 * <p>
 * The worker thread is started on demand by {@link #startDataProvider()}. It
 * processes events only while the associated Inspection Seance remains active
 * and its identifier matches the identifier assigned to this holder.
 * </p>
 * <p>
 * UI events containing a {@link PairDTO} payload are interpreted as page
 * requests, with the page number extracted from the second element of the pair.
 * Events containing an {@link InnerElementRepresentationDTO} payload trigger a
 * request without a specific page number.
 * </p>
 * <p>
 * The holder can stop its worker thread and terminate the current data provider
 * request through {@link #stopDataProvider()}.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class PageableDataProviderHolderImpl implements PageableDataProviderHolder {
	private final PageableDataProvider dataProvider;
	private final int inspectionSeanceId;
	private final Thread thread;
	private final AtomicBoolean started = new AtomicBoolean(false);
	private final AtomicBoolean stopped = new AtomicBoolean(false);
	private final BlockingQueue<AbstractSimpleDebuggerEvent> eventsForProvider = new LinkedBlockingQueue<>();

	/**
	 * Creates a holder for the specified pageable data provider and associates it
	 * with an Inspection Seance.
	 *
	 * @param dataProvider       the pageable data provider managed by this holder
	 * @param inspectionSeanceId the identifier of the associated Inspection Seance
	 */
	public PageableDataProviderHolderImpl(PageableDataProvider dataProvider, int inspectionSeanceId) {
		this.dataProvider = dataProvider;
		this.inspectionSeanceId = inspectionSeanceId;
		this.thread = new Thread(this::starter);
	}

	/**
	 * Adds an event to the queue for subsequent processing by the worker thread.
	 *
	 * @param abstractSimpleDebuggerEvent the event to enqueue
	 */
	@Override
	public void handleEvent(AbstractSimpleDebuggerEvent abstractSimpleDebuggerEvent) {
		eventsForProvider.add(abstractSimpleDebuggerEvent);
	}

	/**
	 * Starts the worker thread if it has not been started previously. Subsequent
	 * calls have no effect.
	 */
	@Override
	public void startDataProvider() {
		if (started.compareAndSet(false, true)) {
			thread.start();
		}
	}

	/**
	 * Stops the worker thread, terminates the current data provider request, and
	 * interrupts the worker thread.
	 */
	@Override
	public void stopDataProvider() {
		stopped.set(true);
		terminateCurrentRequest();
		thread.interrupt();
	}

	@Override
	public PageableDataProvider getDataProvider() {
		return dataProvider;
	}

	@SuppressWarnings({ "unchecked", "unused" })
	private void starter() {
		while (!stopped.get() && DebuggerContext.context().isInspectionSeanceActive()
				&& DebuggerContext.context().getInspectionSeanceId() == inspectionSeanceId) {
			AbstractSimpleDebuggerEvent abstractSimpleDebuggerUIEvent = null;
			try {
				abstractSimpleDebuggerUIEvent = eventsForProvider.poll(1, TimeUnit.SECONDS);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}
			if (Objects.isNull(abstractSimpleDebuggerUIEvent))
				continue;
			if (abstractSimpleDebuggerUIEvent instanceof UIEvent uiEvent) {
				if (uiEvent.getPayload() instanceof PairDTO pair) {
					uiEvent = (UIEvent<PairDTO<InnerElementRepresentationDTO, Integer>>) abstractSimpleDebuggerUIEvent;
					pair = (PairDTO<InnerElementRepresentationDTO, Integer>) uiEvent.getPayload();
					Integer argument = (Integer) pair.getSecond();
					dataProvider.handlePageRequest(argument);
				} else {
					if (uiEvent.getPayload() instanceof InnerElementRepresentationDTO innerElementRepresentationDTO) {
						uiEvent = (UIEvent<InnerElementRepresentationDTO>) abstractSimpleDebuggerUIEvent;
						dataProvider.handlePageRequest(null);
					}
				}
			}
		}
	}

	/**
	 * Terminates the current data provider request if the underlying provider
	 * implements {@link TerminableDataProvider}.
	 */
	@Override
	public void terminateCurrentRequest() {
		if (dataProvider instanceof TerminableDataProvider terminableDataProvider)
			terminableDataProvider.terminateCurrentRequest();
	}
}
