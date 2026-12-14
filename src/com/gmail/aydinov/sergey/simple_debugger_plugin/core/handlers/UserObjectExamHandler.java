package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import java.util.Objects;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.DebuggerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.data_provider.UserObjectAtBreakpointDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.InspectionHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.SimpleDataProviderHolderImpl;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.holder.DataProviderHolder;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;

/**
 * Handles requests to inspect an object from the target application
 * representation captured at a breakpoint.
 * <p>
 * When the user selects an object in the debugger window, the handler initiates
 * its inspection by creating or reusing the corresponding data provider holder.
 * </p>
 * <p>
 * A new {@link UserObjectAtBreakpointDataProvider} is created if no
 * corresponding holder exists. The holder is registered in the Inspection
 * Seance cache and started to process the inspection request.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class UserObjectExamHandler implements UIEventHandler {
	/**
	 * Initiates inspection of an object selected in the target application
	 * representation captured at a breakpoint.
	 * <p>
	 * Adds the selected object to the navigation history and forwards the request
	 * to its data provider holder. If no holder exists, creates and starts one
	 * using {@link UserObjectAtBreakpointDataProvider}.
	 * </p>
	 *
	 * @param abstractUIEventContext        the context of the current Inspection
	 *                                      Seance
	 * @param abstractSimpleDebuggerUIEvent the event containing the selected
	 *                                      object's representation
	 * @return {@code false} in all cases
	 */
	@SuppressWarnings("unchecked")
	@Override
	public boolean handle(HandlerContext abstractUIEventContext, AbstractUIEvent abstractSimpleDebuggerUIEvent) {
		UIEvent<InnerElementRepresentationDTO> uiEvent = null;
		try {
			uiEvent = (UIEvent<InnerElementRepresentationDTO>) abstractSimpleDebuggerUIEvent;
		} catch (ClassCastException castException) {
		}
		if (Objects.isNull(uiEvent))
			return false;
		final long id = uiEvent.getPayload().getObjectId();
		if (!(abstractUIEventContext instanceof InspectionHandlerContext))
			return false;
		final InspectionHandlerContext inspectionHandlerContext = (InspectionHandlerContext) abstractUIEventContext;
		inspectionHandlerContext.getInspectionSeanceCache().addOrModifyBreadCrumb(id, uiEvent,
				uiEvent.getPayload().getElementName(), 0);
		DataProviderHolder dataProviderHolder = inspectionHandlerContext.getInspectionSeanceCache()
				.getDataProviderHolders().get(id);
		if (Objects.nonNull(dataProviderHolder)) {
			dataProviderHolder.handleEvent(uiEvent);
		} else {
			UserObjectAtBreakpointDataProvider userObjectDataProvider = new UserObjectAtBreakpointDataProvider(
					uiEvent.getPayload(), inspectionHandlerContext);
			dataProviderHolder = new SimpleDataProviderHolderImpl(userObjectDataProvider,
					DebuggerContext.context().getInspectionSeanceId());
			inspectionHandlerContext.getInspectionSeanceCache().getDataProviderHolders().put(id, dataProviderHolder);
			inspectionHandlerContext.getInspectionSeanceCache().getDataProviderHolders().get(id).startDataProvider();
			inspectionHandlerContext.getInspectionSeanceCache().getDataProviderHolders().get(id).handleEvent(uiEvent);
		}
		return false;
	}
}
