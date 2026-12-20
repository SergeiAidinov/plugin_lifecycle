package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import java.util.Objects;
import java.util.Optional;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.data_model.TargetApplicationRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.DebuggerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.data_provider.MapDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.PageableDataProviderHolderImpl;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.InspectionHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.holder.DataProviderHolder;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.PageableDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;
import com.sun.jdi.ObjectReference;

/**
 * Handles requests to display pages of entries from a Map during an Inspection
 * Seance.
 * <p>
 * The handler retrieves or reconstructs the map representation and creates a
 * pageable data provider for it. If a data provider holder for the map already
 * exists in the Inspection Seance cache, the request is forwarded to that
 * holder.
 * </p>
 * <p>
 * When creating a new provider, the handler first attempts to locate the map in
 * {@link TargetApplicationRepresentation}. If no representation is found there,
 * it retrieves the corresponding JDI object reference from the Inspection
 * Seance cache and reconstructs the map representation from it.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class UserRequestedMapPageHandler implements UIEventHandler {
	/**
	 * Handles a request to display a page of entries from a Map.
	 * <p>
	 * Checks whether an Inspection Seance is active, records the requested page in
	 * the navigation history, and forwards the request to the corresponding data
	 * provider holder. If no holder exists, retrieves or reconstructs the map
	 * representation, creates and starts a {@link MapDataProvider}, and forwards
	 * the request to the newly created holder.
	 * </p>
	 *
	 * @param abstractUIEventContext        the context of the current Inspection
	 *                                      Seance
	 * @param abstractSimpleDebuggerUIEvent the event containing the map
	 *                                      representation and requested page
	 * @return {@code true} if no Inspection Seance is active; {@code false}
	 *         otherwise
	 */
	@SuppressWarnings("unchecked")
	@Override
	public boolean handle(HandlerContext abstractUIEventContext, AbstractUIEvent abstractSimpleDebuggerUIEvent) {
		if (DebuggerContext.context().isInspectionSeanceActive() == false)
			return true;
		InspectionHandlerContext inspectionHandlerContext = (InspectionHandlerContext) abstractUIEventContext;
		UIEvent<PairDTO<InnerElementRepresentationDTO, Integer>> userReqeustedMapPageEvent = null;
		try {
			userReqeustedMapPageEvent = (UIEvent<PairDTO<InnerElementRepresentationDTO, Integer>>) abstractSimpleDebuggerUIEvent;
		} catch (ClassCastException castException) {
		}
		final long id = userReqeustedMapPageEvent.getPayload().getFirst().getObjectId();
		String descriprion = userReqeustedMapPageEvent.getPayload().getFirst().getElementName() + " page: "
				+ userReqeustedMapPageEvent.getPayload().getSecond();
		inspectionHandlerContext.getInspectionSeanceCache().addOrModifyBreadCrumb(
				userReqeustedMapPageEvent.getPayload().getFirst().getObjectId(), userReqeustedMapPageEvent, descriprion,
				userReqeustedMapPageEvent.getPayload().getSecond());
		DataProviderHolder dataProviderHolder = inspectionHandlerContext.getInspectionSeanceCache()
				.getDataProviderHolders().get(id);
		if (Objects.nonNull(dataProviderHolder)) {
			dataProviderHolder.handleEvent(userReqeustedMapPageEvent);
		} else {
			Optional<UniversalElementRepresentation> i = TargetApplicationRepresentation.getInstance().getAllElements()
					.stream().filter(e -> e instanceof UniversalElementRepresentation)
					.map(e -> (UniversalElementRepresentation) e)
					.filter(e -> Objects.equals(e.getObjectReferenceId(), id)).findAny();
			UniversalElementRepresentation mapRepresentation;
			if (i.isPresent()) {
				mapRepresentation = i.get();
			} else {
				ObjectReference objectReference = inspectionHandlerContext.getInspectionSeanceCache().getLoadedPieces()
						.get(id);
				if (objectReference == null) {
					System.err.println("Map object not found in inspection cache. ID: " + id);
					return false;
				}
				InnerElementRepresentationDTO requestedMap = userReqeustedMapPageEvent.getPayload().getFirst();
				mapRepresentation = UniversalElementRepresentation.fromObjectReference(objectReference,
						requestedMap.getElementName(), requestedMap.getAdditionalInfo(), requestedMap.getElementType(),
						requestedMap.getValueCategory(), requestedMap.getTypeOrReturnType(),
						requestedMap.getObjectId());
			}
			PageableDataProvider mapDataProvider = new MapDataProvider(id, mapRepresentation, inspectionHandlerContext);
			dataProviderHolder = new PageableDataProviderHolderImpl(mapDataProvider,
					DebuggerContext.context().getInspectionSeanceId());
			dataProviderHolder.startDataProvider();
			inspectionHandlerContext.getInspectionSeanceCache().getDataProviderHolders().put(id, dataProviderHolder);
			inspectionHandlerContext.getInspectionSeanceCache().getDataProviderHolders().get(id)
					.handleEvent(userReqeustedMapPageEvent);
		}
		return false;
	}
}
