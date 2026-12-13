package com.gmail.aydinov.sergey.simple_debugger_plugin.core.data_provider;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation.Tag;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.TargetVirtualMachineRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.UniversalElementType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.inspection.InspectionHandlerContext;
import com.gmail.aydinov.sergey.simple_debugger_plugin.core.interfaces.provider.SimpleDataProvider;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.inspection.UserObjectPageDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.SimpleDebuggerEventTypes.SimpleDebuggerEventType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.DebugEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.collectors.SimpleDebuggerEventCollector;
import com.gmail.aydinov.sergey.simple_debugger_plugin.event.debug_event.DebugEvent;
import com.gmail.aydinov.sergey.simple_debugger_plugin.utils.DebugUtils;
import com.sun.jdi.ClassType;
import com.sun.jdi.Field;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.Value;
import com.sun.jdi.VirtualMachine;

/**
 * Builds a representation of an object during an Inspection Seance using its
 * JDI object reference.
 * <p>
 * The provider first attempts to retrieve the object reference from the
 * Inspection Seance cache. If the reference is not cached, it searches for the
 * object in the target JVM using its unique ID.
 * </p>
 * <p>
 * Once the object is located, the provider collects its fields and methods
 * through the JDI API, registers referenced objects in the Inspection Seance
 * cache, and creates a page DTO.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 2.0
 */
public class UserObjectInspectionDataProvider implements SimpleDataProvider {
	private final InnerElementRepresentationDTO innerElementRepresentationDTO;
	private final DebugEventCollector debugEventCollector = SimpleDebuggerEventCollector.instance();
	private final InspectionHandlerContext inspectionHandlerContext;
	private UserObjectPageDTO userObjectPageDTO;
	private long dataProviderHolderId;

	/**
	 * Creates a data provider for the specified object during an Inspection Seance.
	 *
	 * @param innerElementRepresentationDTO the DTO identifying the object
	 * @param inspectionHandlerContext      the context of the current Inspection
	 *                                      Seance
	 */
	public UserObjectInspectionDataProvider(InnerElementRepresentationDTO innerElementRepresentationDTO,
			InspectionHandlerContext inspectionHandlerContext) {
		this.innerElementRepresentationDTO = innerElementRepresentationDTO;
		this.inspectionHandlerContext = inspectionHandlerContext;
	}

	/**
	 * Handles a request to display the inspected object.
	 * <p>
	 * Builds the object page, updates its breadcrumbs using the current Inspection
	 * Seance cache, and publishes the page through a debug event collector.
	 * </p>
	 * <p>
	 * If the object page cannot be built, no event is published.
	 * </p>
	 *
	 * @param innerElementRepresentationDTO the requested element
	 */
	@Override
	public void handleElementRequest(InnerElementRepresentationDTO innerElementRepresentationDTO) {
		userObjectPageDTO = buildPage();
		if (userObjectPageDTO == null) {
			System.err.println("Unable to build user object page.");
			return;
		}
		userObjectPageDTO
				.setBreadcrumbs(inspectionHandlerContext.getInspectionSeanceCache().groupBreadCrumbsintoPairs());
		debugEventCollector.collectDebugEvent(new DebugEvent<>(
				SimpleDebuggerEventType.DISPLAY_PAGE_OF_INSPECTABLE_USER_OBJECT, userObjectPageDTO));
	}

	/**
	 * Retrieves the JDI reference to the requested object and builds its page.
	 * <p>
	 * First searches for the object in the Inspection Seance cache. If the
	 * reference is not found there, searches the target JVM for an object with the
	 * requested unique ID.
	 * </p>
	 * <p>
	 * Once located, the object reference is registered in the Inspection Seance
	 * cache and used to build the page.
	 * </p>
	 *
	 * @return the constructed object page, or {@code null} if the target virtual
	 *         machine is unavailable or the object cannot be found
	 */
	private UserObjectPageDTO buildPage() {
		long requestedObjectId = innerElementRepresentationDTO.getObjectId();
		// First, try to retrieve the object from the inspection cache.
		ObjectReference objectReference = inspectionHandlerContext.getInspectionSeanceCache().getLoadedPieces()
				.get(requestedObjectId);
		// If the object is not cached, search for it in the target JVM.
		if (objectReference == null) {
			VirtualMachine vm = TargetVirtualMachineRepresentation.getInstance().getVirtualMachine();
			if (vm == null) {
				System.err.println("Target Virtual Machine is unavailable.");
				return null;
			}
			search: for (ReferenceType type : vm.allClasses()) {
				if (!(type instanceof ClassType classType)) {
					continue;
				}
				for (ObjectReference object : classType.instances(0)) {
					if (object.uniqueID() == requestedObjectId) {
						objectReference = object;
						break search;
					}
				}
			}
		}
		if (objectReference == null) {
			System.err.println("Object not found in target JVM or inspection cache. ID: " + requestedObjectId);
			return null;
		}
		// Register the inspected object in the inspection cache.
		registerObjectReference(objectReference);
		return build(objectReference);
	}

	/**
	 * Builds a page representation of the specified JDI object.
	 * <p>
	 * Collects the object's fields and methods, creates corresponding universal
	 * element representations, and converts them into DTO entries. Object
	 * references obtained from field values are registered in the Inspection Seance
	 * cache.
	 * </p>
	 *
	 * @param obj the JDI reference to the object being inspected
	 * @return the page DTO representing the object
	 */
	private UserObjectPageDTO build(ObjectReference obj) {
		ReferenceType type = obj.referenceType();
		// ===== ROOT OBJECT =====
		UUID rootId = UUID.randomUUID();
		List<UniversalElementRepresentation> entries = new ArrayList<>();
		// =========================================================
		// FIELDS (instance data)
		// =========================================================
		for (Field field : type.allFields()) {
			try {
				Value value = field.isStatic() ? null : obj.getValue(field);
				ObjectReference fieldObjectReference = value instanceof ObjectReference reference ? reference : null;
				// Register every referenced object in the inspection cache.
				if (fieldObjectReference != null) {
					registerObjectReference(fieldObjectReference);
				}
				UniversalElementRepresentation fieldElement = UniversalElementRepresentation.builder()
						.objectReference(fieldObjectReference).elementName(field.name())
						.additionalInfo(field.typeName()).elementType(UniversalElementType.FIELD)
						.value(String.valueOf(value)).isStatic(field.isStatic())
						.valueCategory(DebugUtils.determineValueCategory(value)).typeOrReturnType(field.typeName())
						.parentUniqueId(rootId).level(1).build();
				entries.add(fieldElement);
			} catch (Exception exception) {
				System.err.println("Unable to inspect field " + field.name() + ": " + exception);
			}
		}
		for (Method method : type.methods()) {
			if (DebugUtils.shouldSkipMethod(method)) {
				continue;
			}
			try {
				String returnValue = method.returnTypeName();
				String params = String.join(", ", method.argumentTypeNames());
				UniversalElementRepresentation methodElement = UniversalElementRepresentation.builder()
						.objectReference(obj).elementName(method.name() + "()").elementType(UniversalElementType.METHOD)
						.value(returnValue + " " + method.name() + "(" + params + ")")
						.typeOrReturnType(method.returnTypeName()).isStatic(method.isStatic()).parentUniqueId(rootId)
						.level(1).build();
				entries.add(methodElement);
			} catch (Exception exception) {
				System.err.println("Unable to inspect method " + method.name() + ": " + exception);
			}
		}
		List<InnerElementRepresentationDTO> dtoEntries = entries.stream()
				.map(InnerElementRepresentationDTO.InnerElementRepresentationDTOFactory::fromElement).toList();
		return UserObjectPageDTO.builder().elementName(obj.type().name()).elementType(obj.type().name())
				.classType(type.name()).entries(dtoEntries).anchorTag(new Tag(rootId, null)).objectId(obj.uniqueID())
				.build();
	}

	/**
	 * Registers an object reference in the current Inspection Seance cache.
	 * <p>
	 * The reference is stored in the {@code loadedPieces} map using its JDI unique
	 * object ID as the key. Null references are ignored.
	 * </p>
	 *
	 * @param objectReference the JDI object reference to register
	 */
	private void registerObjectReference(ObjectReference objectReference) {
		if (objectReference == null) {
			return;
		}
		inspectionHandlerContext.getInspectionSeanceCache().getLoadedPieces().put(objectReference.uniqueID(),
				objectReference);
	}

	@Override
	public long getDataProviderHolderId() {
		return dataProviderHolderId;
	}
}
