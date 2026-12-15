package com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.SortedMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.InspectionSeanceCache;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.holder.DataProviderHolder;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.PairDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.BreadCrumbDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.ui_event.AbstractUIEvent;
import com.sun.jdi.ObjectReference;

/**
 * Provides an implementation of {@link InspectionSeanceCache} using concurrent
 * collections and atomic counters.
 * <p>
 * Maintains data provider holders and loaded object references associated with
 * an Inspection Seance.
 * </p>
 * <p>
 * Stores navigation history in ascending breadcrumb order. Each newly created
 * navigation step receives a sequential order. If a step with the same object
 * identifier and page number already exists, the current navigation position is
 * moved to that step without creating a new entry or modifying the existing
 * step.
 * </p>
 * <p>
 * Maintains the next breadcrumb order and the current navigation position using
 * separate atomic counters.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class InspectionSeanceCacheImpl implements InspectionSeanceCache {
	private final Map<Long, DataProviderHolder> dataProviderHolders = new ConcurrentHashMap<Long, DataProviderHolder>();
	private final Map<Long, ObjectReference> loadedPieces = new ConcurrentHashMap<Long, ObjectReference>();
	private final SortedMap<Integer, NavigationHistoryStep> navigationHistory = new java.util.concurrent.ConcurrentSkipListMap<>();
	private final AtomicInteger breadCrumbOrder = new AtomicInteger(0);
	private final AtomicInteger headPosition = new AtomicInteger(0);

	public InspectionSeanceCacheImpl() {
		super();
	}

	@Override
	public Map<Long, DataProviderHolder> getDataProviderHolders() {
		return dataProviderHolders;
	}

	@Override
	public SortedMap<Integer, NavigationHistoryStep> getBreadcrumbs() {
		return navigationHistory;
	}

	/**
	 * Adds a navigation history step or moves the current navigation position to an
	 * existing matching step.
	 * <p>
	 * A matching step is identified by its object identifier and page number. If a
	 * matching step exists, its breadcrumb order becomes the current navigation
	 * position. Otherwise, a new step is created with the next sequential
	 * breadcrumb order and added to the navigation history.
	 * </p>
	 *
	 * @param objectId        the identifier of the inspected object
	 * @param abstractUIEvent the UI event associated with the navigation step
	 * @param description     the description of the navigation step
	 * @param pageNumber      the collection page number, or {@code null} if the
	 *                        step is not associated with a page
	 */
	@Override
	public void addOrModifyBreadCrumb(Long objectId, AbstractUIEvent abstractUIEvent, String description,
			Integer pageNumber) {
		NavigationHistoryStep desiredNavigationHistoryStep = null;
		for (Entry<Integer, NavigationHistoryStep> entry : navigationHistory.entrySet()) {
			if (Objects.equals(entry.getValue().getPageNumber().orElse(null), pageNumber)
					&& Objects.equals(entry.getValue().getObjectId(), objectId)) {
				desiredNavigationHistoryStep = entry.getValue();
				break;
			}
		}
		if (Objects.nonNull(desiredNavigationHistoryStep)) {
			headPosition.set(desiredNavigationHistoryStep.getBreadCrumbOrder());
		} else {
			int order = breadCrumbOrder.getAndIncrement();
			NavigationHistoryStep breadCrumb = new NavigationHistoryStep(order, objectId, abstractUIEvent, description,
					pageNumber);
			navigationHistory.put(order, breadCrumb);
			headPosition.set(order);
		}
	}

	/**
	 * Converts the navigation history into breadcrumb representations.
	 * <p>
	 * Each resulting pair contains a breadcrumb order and a corresponding
	 * {@link BreadCrumbDTO}. The DTO indicates whether the step represents the
	 * current navigation position.
	 * </p>
	 *
	 * @return a list of breadcrumb order and representation pairs
	 */
	@Override
	public List<PairDTO<Integer, BreadCrumbDTO>> groupBreadCrumbsintoPairs() {
		List<PairDTO<Integer, BreadCrumbDTO>> result = new ArrayList<PairDTO<Integer, BreadCrumbDTO>>();
		for (Entry<Integer, NavigationHistoryStep> orderAndNavigationStep : navigationHistory.entrySet()) {
			final int order = orderAndNavigationStep.getKey();
			final int currentHeadPosition = headPosition.get();
			NavigationHistoryStep step = orderAndNavigationStep.getValue();
			boolean isHead = (order == currentHeadPosition);
			result.add(PairDTO.of(order, new BreadCrumbDTO(order, step.getDescription(), step.getObjectId(),
					step.getPageNumber().orElse(null), isHead)));
		}
		return result;
	}

	/**
	 * Sets the current navigation position to the specified breadcrumb order.
	 *
	 * @param order the breadcrumb order to set as the current position
	 */
	@Override
	public void setHeadPosition(int order) {
		headPosition.set(order);
	}

	@Override
	public Map<Long, ObjectReference> getLoadedPieces() {
		return loadedPieces;
	}
}