package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import java.util.Optional;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.InspectionHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;

/**
 * Handles user requests to cancel an ongoing data loading operation.
 * <p>
 * Identifies the corresponding data provider holder by its ID and, if the
 * holder exists in the Inspection Seance cache, terminates its current request.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class UserCancelledLoading implements UIEventHandler {
	/**
	 * Terminates the current data provider request identified by the event payload.
	 *
	 * @param context the context of the current Inspection Seance
	 * @param event   the cancellation event containing the data provider holder ID
	 * @return {@code false}
	 */
	@Override
	public boolean handle(HandlerContext context, AbstractUIEvent event) {
		@SuppressWarnings("unchecked")
		UIEvent<Long> uiEvent = (UIEvent<Long>) event;
		InspectionHandlerContext inspectionHandlerContext = (InspectionHandlerContext) context;
		Optional.ofNullable(
				inspectionHandlerContext.getInspectionSeanceCache().getDataProviderHolders().get(uiEvent.getPayload()))
				.ifPresent(dataProvider -> dataProvider.terminateCurrentRequest());
		return false;
	}
}
