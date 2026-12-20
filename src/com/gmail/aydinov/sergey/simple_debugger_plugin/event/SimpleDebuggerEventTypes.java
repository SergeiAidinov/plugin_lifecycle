package com.gmail.aydinov.sergey.simple_debugger_plugin.event;

import java.util.EnumSet;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.EmptyHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.IgnoreEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.UserCancelledLoading;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.UserChangedFieldHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.UserChangedVariableHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.UserClickedBreadcrumbHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.UserClosedDebugWindowHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.UserObjectExamHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.UserObjectInspectionSeanceHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.UserRequestedAdditionalInfoAboutObjectInInspectionSeanceHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.UserRequestedCollectionPageHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.UserRequestedMapPageHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.handlers.UserRerquestedAdditionalInfoAboutObjectHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.UIEventHandler;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.TripletDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.UserChangedFieldEventDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.UserChangedVariableEventDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.DebugWindowDataDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.details.UserInstanceDetailsDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection.ArrayPageDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection.MapPageDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection.UserObjectPageDTO;

/**
 * Types of events exchanged between the debugger and the user interface.
 * <p>
 * Each event type defines the expected payload class and, where applicable, the
 * UI event handler responsible for processing the event. The class also
 * provides event classification used for routing inspection events.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public final class SimpleDebuggerEventTypes {
	/**
	 * Private constructor prevents instantiation of this utility class.
	 */
	private SimpleDebuggerEventTypes() {
		// Utility class, prevent instantiation
	}

	/**
	 * Defines all event types exchanged between the debugger and the user
	 * interface.
	 * <p>
	 * Each constant associates an event with its expected payload type and an
	 * optional UI event handler.
	 * </p>
	 */
	public enum SimpleDebuggerEventType {
		// ============= DEBUGGER EVENTS =============
		/** The target application stopped at a breakpoint. */
		STOPPED_AT_BREAKPOINT(DebugWindowDataDTO.class, null),
		/** A method was invoked in the target application. */
		METHOD_INVOKE(String.class, null),
		// ============= DEBUG WINDOW EVENTS =============
		/** Refreshes the debugger console. */
		REFRESH_CONSOLE(String.class, null),
		/** Updates the state of the resume button. */
		SET_RESUME_BUTTON_STATE(Boolean.class, new IgnoreEventHandler()),
		/** The user requested resuming the target application. */
		USER_PRESSED_RESUME_BUTTON(Void.class, new EmptyHandler()),
		/** The user changed a field value. */
		USER_CHANGED_FIELD(UserChangedFieldEventDTO.class, new UserChangedFieldHandler()),
		/** The user changed a variable value. */
		USER_CHANGED_VARIABLE(UserChangedVariableEventDTO.class, new UserChangedVariableHandler()),
		/** The user closed the debug window. */
		USER_CLOSED_DEBUG_WINDOW(Void.class, new UserClosedDebugWindowHandler()),
		/**
		 * The user requested additional information about an object in the debug
		 * session.
		 */
		USER_REQUESTED_ADDITIONAL_INFO_ABOUT_OBJECT_IN_DEBUG_SESSION(InnerElementRepresentationDTO.class,
				new UserRerquestedAdditionalInfoAboutObjectHandler()),
		// ============= INSPECTION WINDOW USER EVENTS =============
		/** The user closed the current inspection session. */
		USER_CLOSED_INSPECTION_SEANCE(null, new IgnoreEventHandler()),
		/** The user requested a page of an inspected collection. */
		USER_REQUESTED_COLLECTION_PAGE(PairDTO.class, new UserRequestedCollectionPageHandler()),
		/** The user requested a page of an inspected map. */
		USER_REQUESTED_MAP_PAGE(PairDTO.class, new UserRequestedMapPageHandler()),
		/**
		 * The user requested additional information about an object in an Inspection
		 * Seance.
		 */
		USER_REQUESTED_ADDITIONAL_INFO_ABOUT_OBJECT_IN_INSPECTION_SEANCE(InnerElementRepresentationDTO.class,
				new UserRequestedAdditionalInfoAboutObjectInInspectionSeanceHandler()),
		/** The user started inspecting an object at a breakpoint. */
		USER_EXAMINES_USER_OBJECT_AT_BREAKPOINT(InnerElementRepresentationDTO.class, new UserObjectExamHandler()),
		/** The user started inspecting an object in a debug session. */
		USER_INSPECTS_USER_OBJECT_IN_DEBUG_SESSION(InnerElementRepresentationDTO.class,
				new UserObjectInspectionSeanceHandler()),
		/** The user started inspecting an object in an Inspection Seance. */
		USER_INSPECTS_USER_OBJECT_IN_INSPECTION_SEANCE(InnerElementRepresentationDTO.class,
				new UserObjectInspectionSeanceHandler()),
		/** The user selected a breadcrumb in the inspection window. */
		USER_CLICKED_BREADCRUMB(PairDTO.class, new UserClickedBreadcrumbHandler()),
		/** The user cancelled a loading operation. */
		USER_CANCELLED_LOADING(Long.class, new UserCancelledLoading()),
		// ============= INSPECTION WINDOW DISPLAY EVENTS =============
		/** Displays additional information about an object in an Inspection Seance. */
		DISPLAY_ADDITIONAL_INFO_ABOUT_OBJECT_IN_INSPECTION_SEANCE(UserInstanceDetailsDTO.class, null),
		/** Displays a page of an inspected iterable. */
		DISPLAY_PAGE_OF_INSPECTABLE_ITERABLE(ArrayPageDTO.class, null),
		/** Displays a page of an inspected map. */
		DISPLAY_PAGE_OF_INSPECTABLE_MAP(MapPageDTO.class, null),
		/** Displays a page of an inspected user object. */
		DISPLAY_PAGE_OF_INSPECTABLE_USER_OBJECT(UserObjectPageDTO.class, null),
		/** Displays the loading popup. */
		SHOW_LOADING_POPUP(TripletDTO.class, null),
		/** Closes the loading popup. */
		CLOSE_LOADING_POPUP(null, null);

		/** The class of the payload expected for this event type. */
		private final Class<?> payloadType;
		/** The UI event handler associated with this event type, if any. */
		private final UIEventHandler uiEventHandler;

		/**
		 * Creates an event type with the specified payload class and UI event handler.
		 *
		 * @param payloadType    the expected payload class, or {@code null} if no
		 *                       payload class is specified
		 * @param uiEventHandler the handler associated with this event type, or
		 *                       {@code null} if no handler is associated
		 */
		SimpleDebuggerEventType(Class<?> payloadType, UIEventHandler uiEventHandler) {
			this.payloadType = payloadType;
			this.uiEventHandler = uiEventHandler;
		}

		/**
		 * Returns the class of the payload expected for this event type.
		 *
		 * @return the payload class, or {@code null} if none is specified
		 */
		public Class<?> getPayloadType() {
			return payloadType;
		}

		/**
		 * Returns the UI event handler associated with this event type.
		 *
		 * @return the associated UI event handler, or {@code null} if none is specified
		 */
		public UIEventHandler getUiEventHandler() {
			return uiEventHandler;
		}
	}
	// --- Event groups used for event routing ---

	/**
	 * Set of event types classified as inspection events.
	 */
	private static final EnumSet<SimpleDebuggerEventType> INSPECTION_EVENTS = EnumSet.of(
			SimpleDebuggerEventType.USER_REQUESTED_COLLECTION_PAGE, SimpleDebuggerEventType.USER_REQUESTED_MAP_PAGE,
			SimpleDebuggerEventType.USER_CLOSED_INSPECTION_SEANCE,
			SimpleDebuggerEventType.DISPLAY_ADDITIONAL_INFO_ABOUT_OBJECT_IN_INSPECTION_SEANCE,
			SimpleDebuggerEventType.DISPLAY_PAGE_OF_INSPECTABLE_ITERABLE,
			SimpleDebuggerEventType.DISPLAY_PAGE_OF_INSPECTABLE_MAP,
			SimpleDebuggerEventType.USER_REQUESTED_ADDITIONAL_INFO_ABOUT_OBJECT_IN_INSPECTION_SEANCE,
			SimpleDebuggerEventType.USER_INSPECTS_USER_OBJECT_IN_INSPECTION_SEANCE,
			SimpleDebuggerEventType.USER_CLICKED_BREADCRUMB, SimpleDebuggerEventType.SHOW_LOADING_POPUP,
			SimpleDebuggerEventType.CLOSE_LOADING_POPUP, SimpleDebuggerEventType.USER_CANCELLED_LOADING,
			SimpleDebuggerEventType.USER_EXAMINES_USER_OBJECT_AT_BREAKPOINT);

	/**
	 * Determines whether the specified event type belongs to the inspection event
	 * group.
	 *
	 * @param type the event type to check
	 * @return {@code true} if the event type is classified as an inspection event;
	 *         {@code false} otherwise
	 */
	public static boolean isInspectionEvent(SimpleDebuggerEventType type) {
		return INSPECTION_EVENTS.contains(type);
	}
}