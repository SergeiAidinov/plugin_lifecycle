package com.gmail.aydinov.sergey.simple_debugger_plugin.ui.window;

import java.util.Objects;

import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CTabFolder;
import org.eclipse.swt.custom.CTabItem;
import org.eclipse.swt.custom.SashForm;
import org.eclipse.swt.layout.FillLayout;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.List;
import org.eclipse.swt.widgets.Shell;

import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.TripletDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.BreadCrumbDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.details.UserInstanceDetailsDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection.ArrayPageDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection.MapPageDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection.UserObjectPageDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes.SimpleDebuggerEventType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.SimpleDebuggerEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.UiEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.debug_event.AbstractDebugEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.debug_event.DebugEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.UIEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.ui.tab.inspect_window_tab.InspectorTab;
import com.gmail.aydinov.sergey.simple_debugger_plugin.ui.tab.inspect_window_tab.IterableInspectorTab;
import com.gmail.aydinov.sergey.simple_debugger_plugin.ui.tab.inspect_window_tab.MapInspectorTab;
import com.gmail.aydinov.sergey.simple_debugger_plugin.ui.tab.inspect_window_tab.UserObjectStructureTab;

/**
 * Provides the user interface for inspecting collections, maps, and
 * user-defined objects during an Inspection Seance.
 * <p>
 * The window consists of a navigation panel displaying breadcrumbs and a tab
 * area used to present the inspected object. Depending on the inspected
 * element, it displays an iterable, map, or user object inspection tab.
 * </p>
 * <p>
 * The window processes debugger events to update inspection pages, display
 * additional object information, and manage loading notifications. Navigation
 * selections are communicated to the debugger through UI events.
 * </p>
 * <p>
 * The window also manages the lifecycle of the Inspection Seance by notifying
 * the debugger when the user closes it.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class UniversalInspectorWindow {
	private static UniversalInspectorWindow INSTANCE;
	private static final String HEAD_SIGN = "➤ ";
	private static final String EMPTY_SIGN = "  ";
	private LoadingWindow loadingWindow = null;
	private final UiEventCollector uiEventCollector = SimpleDebuggerEventCollector.instance();
	private java.util.List<PairDTO<Integer, BreadCrumbDTO>> currentBreadcrumbs = java.util.Collections.emptyList();
	private final Shell shell;
	private final List navigationList;
	private final CTabFolder tabFolder;
	// Tabs
	private InspectorTab iterableInspectorTab;
	private CTabItem collectionTabItem;
	private InspectorTab mapInspectorTab;
	private CTabItem mapTabItem;
	private InspectorTab userObjectTab;
	private CTabItem userObjectTabItem;

	private enum InspectionTabs {
		NONE, COLLECTION, MAP, USER_OBJECT
	}

	private static InspectionTabs currentTab = InspectionTabs.NONE;

	/**
	 * Creates and initializes the universal object inspector window.
	 * <p>
	 * The window contains a breadcrumb navigation panel and a tab area for
	 * displaying inspected objects. It also registers a listener that handles
	 * requests to close the window.
	 * </p>
	 */
	private UniversalInspectorWindow() {
		Display display = Display.getDefault();
		shell = new Shell(display);
		shell.setImage(SimpleDebugerWindowsManager.instance().icons.get("inspection_seance").getFirst());
		shell.setText("Universal Object Inspector");
		shell.setSize(900, 700);
		shell.setLayout(new FillLayout());
		SashForm sash = new SashForm(shell, SWT.HORIZONTAL);
		// Left navigation panel
		Composite leftPanel = new Composite(sash, SWT.BORDER);
		leftPanel.setLayout(new GridLayout(1, false));
		leftPanel.setLayoutData(new GridData(150, SWT.FILL, false, true));
		navigationList = new List(leftPanel, SWT.BORDER | SWT.V_SCROLL);
		navigationList.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));
		navigationList.addListener(SWT.Selection, e -> {
			int index = navigationList.getSelectionIndex();
			if (index < 0 || index >= currentBreadcrumbs.size()) {
				return;
			}
			PairDTO<Integer, BreadCrumbDTO> breadcrumbPair = currentBreadcrumbs.get(index);
			PairDTO<Integer, BreadCrumbDTO> bp = PairDTO.of(breadcrumbPair.getSecond().getBreadCrumbOrder(),
					breadcrumbPair.getSecond());
			uiEventCollector.collectUiEvent(new UIEvent<>(SimpleDebuggerEventType.USER_CLICKED_BREADCRUMB, bp));
		});
		// Right tab panel
		Composite rightPanel = new Composite(sash, SWT.BORDER);
		rightPanel.setLayout(new FillLayout());
		tabFolder = new CTabFolder(rightPanel, SWT.BORDER);
		sash.setWeights(new int[] { 20, 80 });
		shell.addListener(SWT.Close, e -> {
			e.doit = false;
			close();
		});
		shell.open();
	}

	/**
	 * Returns the singleton instance of the universal inspector window.
	 * <p>
	 * If the instance does not exist, a new window is created.
	 * </p>
	 *
	 * @return the singleton universal inspector window
	 */
	public static UniversalInspectorWindow getInstance() {
		if (INSTANCE == null) {
			INSTANCE = new UniversalInspectorWindow();
		}
		return INSTANCE;
	}
	// =========================================================
	// Tab management
	// =========================================================

	private void hideAllTabs() {
		if (iterableInspectorTab != null && !iterableInspectorTab.getControl().isDisposed())
			iterableInspectorTab.getControl().setVisible(false);
		if (mapInspectorTab != null && !mapInspectorTab.getControl().isDisposed())
			mapInspectorTab.getControl().setVisible(false);
	}

	private void disposeAllTabs() {
		for (CTabItem item : tabFolder.getItems()) {
			if (!item.isDisposed()) {
				item.dispose();
			}
		}
		// Reset references (important!)
		iterableInspectorTab = null;
		collectionTabItem = null;
		mapInspectorTab = null;
		mapTabItem = null;
		userObjectTab = null;
		userObjectTabItem = null;
	}

	private void showTab(CTabItem tabItem, Composite content) {
		hideAllTabs();
		content.setVisible(true);
		tabFolder.setSelection(tabItem);
		tabFolder.layout(true, true);
	}

	private InspectorTab createIterableTabIfNeeded() {
		if (iterableInspectorTab == null || collectionTabItem == null) {
			iterableInspectorTab = new IterableInspectorTab(tabFolder);
			collectionTabItem = new CTabItem(tabFolder, SWT.NONE);
			collectionTabItem.setText("Iterable");
			collectionTabItem.setControl(iterableInspectorTab.getControl());
		}
		return iterableInspectorTab;
	}

	private void createMapTabIfNeeded() {
		if (mapInspectorTab == null || mapTabItem == null) {
			mapInspectorTab = new MapInspectorTab(tabFolder);
			mapTabItem = new CTabItem(tabFolder, SWT.NONE);
			mapTabItem.setText("Map");
			mapTabItem.setControl(mapInspectorTab.getControl());
		}
	}

	/**
	 * Displays a page of an inspected iterable object.
	 * <p>
	 * The existing tabs are disposed, an iterable inspection tab is created, and
	 * the supplied page is displayed. Breadcrumb navigation is updated using the
	 * breadcrumbs contained in the page.
	 * </p>
	 * <p>
	 * The UI update is scheduled asynchronously on the SWT display thread. If the
	 * tab folder has already been disposed, the method returns without performing
	 * the update.
	 * </p>
	 *
	 * @param payload the page containing iterable inspection data
	 */
	public void showIterableTab(ArrayPageDTO payload) {
		if (tabFolder.isDisposed())
			return;
		Display.getDefault().asyncExec(() -> {
			disposeAllTabs();
			createIterableTabIfNeeded();
			iterableInspectorTab.showPage(payload);
			showBreadcrumbs(payload.getBreadcrumbs());
			showTab(collectionTabItem, iterableInspectorTab.getControl());
			currentTab = InspectionTabs.COLLECTION;
		});
	}

	/**
	 * Displays a page of an inspected map.
	 * <p>
	 * The existing tabs are disposed, a map inspection tab is created, and the
	 * supplied page is displayed.
	 * </p>
	 * <p>
	 * The UI update is scheduled asynchronously on the SWT display thread. If the
	 * tab folder has already been disposed, the method returns without performing
	 * the update.
	 * </p>
	 *
	 * @param page the page containing map inspection data
	 */
	public void showMapTab(MapPageDTO<InnerElementRepresentationDTO, InnerElementRepresentationDTO> page) {
		if (tabFolder.isDisposed())
			return;
		Display.getDefault().asyncExec(() -> {
			disposeAllTabs();
			createMapTabIfNeeded();
			mapInspectorTab.showPage(page);
			showTab(mapTabItem, mapInspectorTab.getControl());
			currentTab = InspectionTabs.MAP;
		});
	}

	/**
	 * Displays a page of an inspected user-defined object.
	 * <p>
	 * The existing tabs are disposed, a user object inspection tab is created, and
	 * the supplied page is displayed. Breadcrumb navigation is updated using the
	 * breadcrumbs contained in the page.
	 * </p>
	 * <p>
	 * The UI update is scheduled asynchronously on the SWT display thread. If the
	 * tab folder has already been disposed, the method returns without performing
	 * the update.
	 * </p>
	 *
	 * @param userObjectPageDTO the page containing user object inspection data
	 */
	public void showUserObjectTab(UserObjectPageDTO userObjectPageDTO) {
		if (tabFolder.isDisposed())
			return;
		Display.getDefault().asyncExec(() -> {
			disposeAllTabs();
			createUserObjectTabIfNeeded("USER OBJ.");
			userObjectTab.showPage(userObjectPageDTO);
			showBreadcrumbs(userObjectPageDTO.getBreadcrumbs());
			showTab(userObjectTabItem, userObjectTab.getControl());
			currentTab = InspectionTabs.USER_OBJECT;
		});
	}

	private void createUserObjectTabIfNeeded(String title) {
		if (userObjectTab == null || userObjectTabItem == null) {
			userObjectTab = new UserObjectStructureTab(tabFolder);
			userObjectTabItem = new CTabItem(tabFolder, SWT.NONE);
			userObjectTabItem.setText(title);
			userObjectTabItem.setControl(userObjectTab.getControl());
		}
	}

	/**
	 * Handles debugger events related to the current Inspection Seance.
	 * <p>
	 * Depending on the event type, this method displays an inspection page, shows
	 * additional information about an object, or opens and closes the loading
	 * window.
	 * </p>
	 *
	 * @param event the debugger event to process
	 */
	@SuppressWarnings({ "unchecked", "static-access" })
	public void handleDebugEvent(AbstractDebugEvent event) {
		switch (event.getType()) {
		case DISPLAY_PAGE_OF_INSPECTABLE_ITERABLE -> {
			DebugEvent<ArrayPageDTO> e = (DebugEvent<ArrayPageDTO>) event;
			showIterableTab(e.getPayload());
		}
		case DISPLAY_PAGE_OF_INSPECTABLE_MAP -> {
			DebugEvent<MapPageDTO<InnerElementRepresentationDTO, InnerElementRepresentationDTO>> e = (DebugEvent<MapPageDTO<InnerElementRepresentationDTO, InnerElementRepresentationDTO>>) event;
			showBreadcrumbs(e.getPayload().getBreadcrumbs());
			showMapTab(e.getPayload());
		}
		case DISPLAY_PAGE_OF_INSPECTABLE_USER_OBJECT -> {
			DebugEvent<UserObjectPageDTO> e = (DebugEvent<UserObjectPageDTO>) event;
			showBreadcrumbs(e.getPayload().getBreadcrumbs());
			showUserObjectTab(e.getPayload());
		}
		case DISPLAY_ADDITIONAL_INFO_ABOUT_OBJECT_IN_INSPECTION_SEANCE -> {
			DebugEvent<UserInstanceDetailsDTO> e = (DebugEvent<UserInstanceDetailsDTO>) event;
			if (currentTab == InspectionTabs.COLLECTION) {
				iterableInspectorTab.showFieldInfoPopupFromBackend(e.getPayload());
			} else if (currentTab == InspectionTabs.USER_OBJECT) {
				userObjectTab.showFieldInfoPopupFromBackend(e.getPayload());
			}
		}
		case SHOW_LOADING_POPUP -> {
			DebugEvent<TripletDTO<String, Integer, Long>> e = (DebugEvent<TripletDTO<String, Integer, Long>>) event;
			if (Objects.isNull(loadingWindow))
				loadingWindow = new LoadingWindow(e.getPayload().getThird());
			loadingWindow.setMessage(e.getPayload().getFirst());
			loadingWindow.show();
		}
		case CLOSE_LOADING_POPUP -> {
			if (Objects.nonNull(loadingWindow))
				loadingWindow.close();
		}
		default -> {
		}
		}
	}
	// =========================================================
	// Window management
	// =========================================================

	/**
	 * Activates the inspector window if it has not been disposed.
	 */
	public void open() {
		if (!shell.isDisposed())
			shell.forceActive();
	}

	/**
	 * Closes the inspector window and ends the current Inspection Seance.
	 * <p>
	 * The shell is disposed asynchronously on the SWT display thread. The singleton
	 * instance is reset, and a UI event is published to notify the debugger that
	 * the user has closed the Inspection Seance.
	 * </p>
	 */
	public void close() {
		Display.getDefault().asyncExec(() -> {
			if (!shell.isDisposed())
				shell.dispose();
			INSTANCE = null;
			uiEventCollector.collectUiEvent(new UIEvent<>(SimpleDebuggerEventType.USER_CLOSED_INSPECTION_SEANCE, null));
		});
	}

	/**
	 * Returns the SWT shell associated with the inspector window.
	 *
	 * @return the inspector window shell
	 */
	public Shell getShell() {
		return shell;
	}

	private void showBreadcrumbs(java.util.List<PairDTO<Integer, BreadCrumbDTO>> list) {
		if (navigationList.isDisposed())
			return;
		Display.getDefault().asyncExec(() -> {
			navigationList.removeAll();
			currentBreadcrumbs = list;
			for (int i = 0; i < list.size(); i++) {
				Integer item = list.get(i).getFirst();
				String prefix = list.get(i).getSecond().doesHoldHead() ? HEAD_SIGN : EMPTY_SIGN;
				String text = item + " " + prefix + list.get(i).getSecond().getDescription();
				navigationList.add(text);
			}
		});
	}
}