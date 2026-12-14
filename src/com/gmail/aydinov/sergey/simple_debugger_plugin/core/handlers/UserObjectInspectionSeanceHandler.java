package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import java.util.Objects;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.DebuggerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.data_provider.UserObjectInspectionDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.InspectionHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.SimpleDataProviderHolderImpl;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.holder.DataProviderHolder;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.SimpleDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;

/**
 * Handles requests to inspect objects during an Inspection Seance.
 * <p>
 * When the user navigates to an object referenced by the currently inspected
 * object, the handler adds the object to the navigation history and delegates
 * the inspection request to its data provider.
 * </p>
 * <p>
 * If a data provider holder for the requested object already exists in the
 * Inspection Seance cache, the request is forwarded to its data provider.
 * Otherwise, a new {@link UserObjectInspectionDataProvider} and its
 * corresponding holder are created, registered in the cache, and started.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class UserObjectInspectionSeanceHandler implements UIEventHandler {
	/**
	 * Handles a request to inspect an object during an Inspection Seance.
	 * <p>
	 * Adds the requested object to the navigation history and forwards the request
	 * to its data provider. If no corresponding data provider holder exists,
	 * creates and starts one using {@link UserObjectInspectionDataProvider}.
	 * </p>
	 *
	 * @param abstractUIEventContext        the context of the current Inspection
	 *                                      Seance
	 * @param abstractSimpleDebuggerUIEvent the event containing the object
	 *                                      inspection request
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
		final InspectionHandlerContext inspectionHandlerContext = (InspectionHandlerContext) abstractUIEventContext;
		inspectionHandlerContext.getInspectionSeanceCache().addOrModifyBreadCrumb(id, uiEvent,
				uiEvent.getPayload().getValue(), 0);
		DataProviderHolder dataProviderHolder = inspectionHandlerContext.getInspectionSeanceCache()
				.getDataProviderHolders().get(id);
		if (Objects.nonNull(dataProviderHolder)) {
			SimpleDataProvider simpleDataProvider = (SimpleDataProvider) dataProviderHolder.getDataProvider();
			simpleDataProvider.handleElementRequest(uiEvent.getPayload());
		} else {
			UserObjectInspectionDataProvider userObjectInspectionDataProvider = new UserObjectInspectionDataProvider(
					uiEvent.getPayload(), inspectionHandlerContext);
			dataProviderHolder = new SimpleDataProviderHolderImpl(userObjectInspectionDataProvider,
					DebuggerContext.context().getInspectionSeanceId());
			inspectionHandlerContext.getInspectionSeanceCache().getDataProviderHolders().put(id, dataProviderHolder);
			inspectionHandlerContext.getInspectionSeanceCache().getDataProviderHolders().get(id).startDataProvider();
			inspectionHandlerContext.getInspectionSeanceCache().getDataProviderHolders().get(id).handleEvent(uiEvent);
		}
		return false;
	}
}
