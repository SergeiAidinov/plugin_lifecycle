package com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces;

import java.util.List;
import java.util.Map;
import java.util.SortedMap;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.NavigationHistoryStep;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.holder.DataProviderHolder;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.BreadCrumbDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.sun.jdi.ObjectReference;

/**
 * Defines a cache for storing data and navigation state associated with an
 * Inspection Seance.
 * <p>
 * The cache maintains data provider holders and loaded object references,
 * allowing inspection handlers to access previously created providers and
 * retrieved objects.
 * </p>
 * <p>
 * It also maintains the navigation history used to represent the user's
 * navigation through inspected objects and collection pages. The history can be
 * converted into breadcrumb data transfer objects for presentation in the
 * debugger UI, with the current navigation position identified.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public interface InspectionSeanceCache {
	/**
	 * Returns the data provider holders maintained by this cache.
	 *
	 * @return a map of data provider holders indexed by object identifiers
	 */
	Map<Long, DataProviderHolder> getDataProviderHolders();

	/**
	 * Returns the navigation history maintained by this cache.
	 *
	 * @return a sorted map of navigation history steps indexed by their breadcrumb
	 *         order
	 */
	SortedMap<Integer, NavigationHistoryStep> getBreadcrumbs();

	/**
	 * Adds a navigation history step or updates the current navigation position if
	 * a matching step already exists.
	 * <p>
	 * A matching step is identified by the object identifier and page number. If
	 * such a step exists, it becomes the current navigation position. Otherwise, a
	 * new step is created and added to the history.
	 * </p>
	 *
	 * @param objectId        the identifier of the inspected object
	 * @param abstractUIEvent the UI event associated with the navigation step
	 * @param description     the description displayed in the breadcrumb
	 * @param pageNumber      the collection page number, or {@code null} if the
	 *                        navigation step is not associated with a page
	 */
	void addOrModifyBreadCrumb(Long objectId, AbstractUIEvent abstractUIEvent, String description, Integer pageNumber);

	/**
	 * Groups the navigation history into pairs containing breadcrumb order and the
	 * corresponding UI representation.
	 * <p>
	 * Each breadcrumb representation indicates whether it corresponds to the
	 * current navigation position.
	 * </p>
	 *
	 * @return a list of breadcrumb order and representation pairs
	 */
	List<PairDTO<Integer, BreadCrumbDTO>> groupBreadCrumbsintoPairs();

	/**
	 * Sets the current position in the navigation history.
	 *
	 * @param position the breadcrumb order to set as the current position
	 */
	void setHeadPosition(int position);

	/**
	 * Returns the object references loaded during the Inspection Seance.
	 *
	 * @return a map of loaded object references indexed by their identifiers
	 */
	Map<Long, ObjectReference> getLoadedPieces();
}