package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import java.util.Objects;
import java.util.Optional;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.data_model.TargetApplicationRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.DebuggerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.data_provider.IterableDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.InspectionHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.PageableDataProviderHolderImpl;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.holder.DataProviderHolder;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.PageableDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;
import com.sun.jdi.ObjectReference;

/**
 * Handles requests to display pages of elements in an Iterable collection
 * during an Inspection Seance.
 * <p>
 * The handler retrieves or reconstructs the collection representation and
 * creates a pageable data provider for it. If a data provider holder for the
 * collection already exists in the Inspection Seance cache, the request is
 * forwarded to that holder.
 * </p>
 * <p>
 * When creating a new provider, the handler first attempts to locate the
 * collection in {@link TargetApplicationRepresentation}. If no representation
 * is found there, it retrieves the corresponding JDI object reference from the
 * Inspection Seance cache and reconstructs the collection representation from
 * it.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class UserRequestedCollectionPageHandler implements UIEventHandler {
	/**
	 * Handles a request to display a page of elements from an Iterable collection.
	 * <p>
	 * Records the requested page in the Inspection Seance navigation history. If a
	 * data provider holder for the collection already exists, forwards the request
	 * to it. Otherwise, retrieves or reconstructs the collection representation,
	 * creates and starts an {@link IterableDataProvider}, and forwards the request
	 * to the newly created holder.
	 * </p>
	 *
	 * @param abstractUIEventContext        the context of the current Inspection
	 *                                      Seance
	 * @param abstractSimpleDebuggerUIEvent the event containing the collection
	 *                                      representation and requested page
	 * @return {@code false} in all cases
	 */
	@SuppressWarnings("unchecked")
	@Override
	public boolean handle(HandlerContext abstractUIEventContext, AbstractUIEvent abstractSimpleDebuggerUIEvent) {
		if (!(abstractUIEventContext instanceof InspectionHandlerContext))
			return false;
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
			UniversalElementRepresentation collectionRepresentation;
			if (i.isPresent()) {
				collectionRepresentation = i.get();
			} else {
				ObjectReference objectReference = inspectionHandlerContext.getInspectionSeanceCache().getLoadedPieces()
						.get(id);
				if (objectReference == null) {
					System.err.println("Object not found in inspection cache. ID: " + id);
					return false;
				}
				InnerElementRepresentationDTO requestedCollection = userReqeustedMapPageEvent.getPayload().getFirst();
				collectionRepresentation = UniversalElementRepresentation.fromObjectReference(objectReference,
						requestedCollection.getElementName(), requestedCollection.getAdditionalInfo(),
						requestedCollection.getElementType(), requestedCollection.getValueCategory(),
						requestedCollection.getTypeOrReturnType(), requestedCollection.getObjectId());
			}
			PageableDataProvider pageableDataProvider = new IterableDataProvider(id, collectionRepresentation,
					inspectionHandlerContext);
			dataProviderHolder = new PageableDataProviderHolderImpl(pageableDataProvider,
					DebuggerContext.context().getInspectionSeanceId());
			dataProviderHolder.startDataProvider();
			inspectionHandlerContext.getInspectionSeanceCache().getDataProviderHolders().put(id, dataProviderHolder);
			inspectionHandlerContext.getInspectionSeanceCache().getDataProviderHolders().get(id)
					.handleEvent(userReqeustedMapPageEvent);
		}
		return false;
	}
}