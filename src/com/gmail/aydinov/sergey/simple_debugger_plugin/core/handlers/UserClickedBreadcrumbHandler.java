package com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers;

import java.util.Objects;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.HandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.InspectionHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.NavigationHistoryStep;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.SimpleDebuggerEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.UiEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;

/**
 * Handles user clicks on breadcrumbs in the Inspection Seance navigation
 * history.
 * <p>
 * Retrieves the navigation history step corresponding to the selected
 * breadcrumb and submits its associated UI event for priority processing. The
 * selected breadcrumb position is also stored in the
 * {@link InspectionHandlerContext}.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 */
public class UserClickedBreadcrumbHandler implements UIEventHandler {
	private final UiEventCollector uiEventCollector = SimpleDebuggerEventCollector.instance();

	/**
	 * Handles a breadcrumb click by retrieving the corresponding navigation history
	 * step and submitting its UI event for priority processing.
	 * <p>
	 * If the selected breadcrumb has a corresponding history step, updates the
	 * header order in the Inspection Handler Context and submits the associated
	 * event through the UI event collector.
	 * </p>
	 *
	 * @param context the context of the current Inspection Seance
	 * @param event   the event containing the selected breadcrumb position
	 * @return {@code false} in all cases
	 */
	@SuppressWarnings("unchecked")
	@Override
	public boolean handle(HandlerContext context, AbstractUIEvent event) {
		UIEvent<PairDTO<Integer, ?>> uiEvent = (UIEvent<PairDTO<Integer, ?>>) event;
		InspectionHandlerContext inspectionHandlerContext = (InspectionHandlerContext) context;
		NavigationHistoryStep breadCrumb = inspectionHandlerContext.getInspectionSeanceCache().getBreadcrumbs()
				.get(uiEvent.getPayload().getFirst());
		if (Objects.nonNull(breadCrumb)) {
			inspectionHandlerContext.setHeaderOrder(uiEvent.getPayload().getFirst());
			uiEventCollector.submitPriorityEvent(breadCrumb.getAbstractUIEvent());
		}
		return false;
	}
}
