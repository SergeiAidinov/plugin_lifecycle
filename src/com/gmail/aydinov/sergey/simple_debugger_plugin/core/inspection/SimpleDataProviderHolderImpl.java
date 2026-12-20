package com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.holder.DataProviderHolder;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.DataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.SimpleDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.AbstractSimpleDebuggerEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;

/**
 * Provides a holder for a {@link SimpleDataProvider} within an Inspection
 * Seance.
 * <p>
 * The holder forwards element inspection requests directly to the underlying
 * data provider. Requests can be submitted either through
 * {@link #handleElementRequest(InnerElementRepresentationDTO)} or by passing an
 * appropriate UI event to {@link #handleEvent(AbstractSimpleDebuggerEvent)}.
 * </p>
 * <p>
 * Unlike pageable data provider holders, this implementation does not create or
 * manage a dedicated worker thread. Its lifecycle control methods do not
 * perform any operations.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class SimpleDataProviderHolderImpl implements DataProviderHolder {
	private final SimpleDataProvider simpleDataProvider;
	private final int inspectionSeanceId;

	/**
	 * Creates a holder for the specified simple data provider and associates it
	 * with an Inspection Seance.
	 *
	 * @param simpleDataProvider the simple data provider managed by this holder
	 * @param inspectionSeanceId the identifier of the associated Inspection Seance
	 */
	public SimpleDataProviderHolderImpl(SimpleDataProvider simpleDataProvider, int inspectionSeanceId) {
		this.simpleDataProvider = simpleDataProvider;
		this.inspectionSeanceId = inspectionSeanceId;
	}

	public long getDataProviderHolderId() {
		return inspectionSeanceId;
	}

	/**
	 * Forwards an element inspection request to the underlying data provider.
	 *
	 * @param innerElementRepresentationDTO the representation of the element to
	 *                                      inspect
	 */
	public void handleElementRequest(InnerElementRepresentationDTO innerElementRepresentationDTO) {
		simpleDataProvider.handleElementRequest(innerElementRepresentationDTO);
	}

	/**
	 * Extracts the element representation from the supplied UI event and forwards
	 * it to the underlying data provider.
	 *
	 * @param abstractSimpleDebuggerEvent the UI event containing the element
	 *                                    representation
	 */
	@Override
	public void handleEvent(AbstractSimpleDebuggerEvent abstractSimpleDebuggerEvent) {
		AbstractUIEvent event = (AbstractUIEvent) abstractSimpleDebuggerEvent;
		@SuppressWarnings("unchecked")
		UIEvent<InnerElementRepresentationDTO> uiEvent = (UIEvent<InnerElementRepresentationDTO>) event;
		simpleDataProvider.handleElementRequest(uiEvent.getPayload());
	}

	@Override
	public void startDataProvider() {
	}

	@Override
	public void terminateCurrentRequest() {
	}

	@Override
	public DataProvider getDataProvider() {
		return simpleDataProvider;
	}
}
