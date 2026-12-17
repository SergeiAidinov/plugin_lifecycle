package com.gmail.aydinov.sergey.simple_debugger_plugin.utils;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.AbstractElementRepresentation.Tag;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.CurrentRole;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.UniversalElementType;
import com.gmail.aydinov.sergey.simple_debugger_plugin.abstraction.UniversalElementRepresentation.ValueCategory;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.MethodCallInStackDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.TargetApplicationMethodParameterDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.TripletDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.UserInvokedMethodEventDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.dto.ui_dto.InnerElementRepresentationDTO;
import com.gmail.aydinov.sergey.simple_debugger_plugin.logging.SimpleDebuggerLogger;
import com.sun.jdi.AbsentInformationException;
import com.sun.jdi.ArrayReference;
import com.sun.jdi.BooleanValue;
import com.sun.jdi.ByteValue;
import com.sun.jdi.CharValue;
import com.sun.jdi.ClassNotLoadedException;
import com.sun.jdi.ClassType;
import com.sun.jdi.DoubleValue;
import com.sun.jdi.Field;
import com.sun.jdi.FloatValue;
import com.sun.jdi.IncompatibleThreadStateException;
import com.sun.jdi.IntegerValue;
import com.sun.jdi.InterfaceType;
import com.sun.jdi.InvocationException;
import com.sun.jdi.LocalVariable;
import com.sun.jdi.Location;
import com.sun.jdi.LongValue;
import com.sun.jdi.Method;
import com.sun.jdi.ObjectReference;
import com.sun.jdi.PrimitiveType;
import com.sun.jdi.PrimitiveValue;
import com.sun.jdi.ReferenceType;
import com.sun.jdi.ShortValue;
import com.sun.jdi.StackFrame;
import com.sun.jdi.StringReference;
import com.sun.jdi.ThreadReference;
import com.sun.jdi.Type;
import com.sun.jdi.VMDisconnectedException;
import com.sun.jdi.Value;
import com.sun.jdi.VirtualMachine;
import com.sun.jdi.event.BreakpointEvent;

/**
 * Provides utility methods for debugger operations and data processing.
 * <p>
 * This class contains helper methods for interacting with JDI objects,
 * retrieving information about stack frames, fields and local variables,
 * inspecting collections and maps, converting values, and building
 * representations of debugging data.
 * </p>
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public class DebugUtils {
	/** Placeholder used when type information is unavailable. */
	public static final String N_A = "[N/A]";
	/** Default number of elements retrieved per page. */
	public static final int PAGE_SIZE = 20;
	/** Indentation string used when building textual descriptions. */
	public static final String GAP = "  ";

	/**
	 * Creates a JDI value from the supplied string for a local variable. Supports
	 * primitive types and {@code java.lang.String}.
	 *
	 * @param virtualMachine the target application's virtual machine
	 * @param localVariable  the local variable whose type determines the resulting
	 *                       value
	 * @param sourceString   the textual representation of the value
	 * @return the corresponding JDI value
	 * @throws IllegalArgumentException if the variable type is unsupported
	 */
	public static Value createJdiValueFromString(VirtualMachine virtualMachine, LocalVariable localVariable,
			String sourceString) {
		String type = localVariable.typeName();
		switch (type) {
		case "int":
			return virtualMachine.mirrorOf(Integer.parseInt(sourceString));
		case "long":
			return virtualMachine.mirrorOf(Long.parseLong(sourceString));
		case "short":
			return virtualMachine.mirrorOf(Short.parseShort(sourceString));
		case "byte":
			return virtualMachine.mirrorOf(Byte.parseByte(sourceString));
		case "char":
			return virtualMachine.mirrorOf(sourceString.charAt(0));
		case "boolean":
			return virtualMachine.mirrorOf(Boolean.parseBoolean(sourceString));
		case "float":
			return virtualMachine.mirrorOf(Float.parseFloat(sourceString));
		case "double":
			return virtualMachine.mirrorOf(Double.parseDouble(sourceString));
		case "java.lang.String":
			return virtualMachine.mirrorOf(sourceString);
		default:
			throw new IllegalArgumentException("Unsupported type: " + type);
		}
	}

	/**
	 * Creates a JDI Value from a string to set it to a local variable or field.
	 *
	 * @param virtualMachine  Target process VirtualMachine
	 * @param varType         Variable type (LocalVariable.type() or Field.type())
	 * @param textValue       String value from UI
	 * @param threadReference Thread where boxed objects are created
	 * @return the JDI value created from the supplied text
	 */
	public static Value createJdiObjectFromString(VirtualMachine virtualMachine, Type varType, String textValue,
			ThreadReference threadReference) {
		if (Objects.isNull(textValue)) {
			return nullJdiValue(virtualMachine, varType);
		}
		String trimmed = textValue.trim();
		// 1. null
		if (trimmed.equals("null"))
			return nullJdiValue(virtualMachine, varType);
		String typeName = varType.name();
		// 2. Primitives
		try {
			switch (typeName) {
			case "int":
				return virtualMachine.mirrorOf(Integer.parseInt(trimmed));
			case "long":
				return virtualMachine.mirrorOf(Long.parseLong(trimmed));
			case "float":
				return virtualMachine.mirrorOf(Float.parseFloat(trimmed));
			case "double":
				return virtualMachine.mirrorOf(Double.parseDouble(trimmed));
			case "boolean":
				return virtualMachine.mirrorOf(Boolean.parseBoolean(trimmed));
			case "char":
				if (trimmed.length() == 1)
					return virtualMachine.mirrorOf(trimmed.charAt(0));
				else if (trimmed.startsWith("'") && trimmed.endsWith("'") && trimmed.length() == 3)
					return virtualMachine.mirrorOf(trimmed.charAt(1));
				break;
			case "byte":
				return virtualMachine.mirrorOf(Byte.parseByte(trimmed));
			case "short":
				return virtualMachine.mirrorOf(Short.parseShort(trimmed));
			}
		} catch (Exception e) {
			throw new RuntimeException("Cannot parse primitive for type: " + typeName + " value: " + trimmed, e);
		}
		// 3. String
		if ("java.lang.String".equals(typeName)) {
			if (trimmed.startsWith("\"") && trimmed.endsWith("\"") && trimmed.length() >= 2)
				trimmed = trimmed.substring(1, trimmed.length() - 1);
			return virtualMachine.mirrorOf(trimmed);
		}
		// 4. Boxing types
		switch (typeName) {
		case "java.lang.Integer":
			return newBoxed(virtualMachine, (ClassType) varType, virtualMachine.mirrorOf(Integer.parseInt(trimmed)),
					threadReference);
		case "java.lang.Long":
			return newBoxed(virtualMachine, (ClassType) varType, virtualMachine.mirrorOf(Long.parseLong(trimmed)),
					threadReference);
		case "java.lang.Boolean":
			return newBoxed(virtualMachine, (ClassType) varType, virtualMachine.mirrorOf(Boolean.parseBoolean(trimmed)),
					threadReference);
		case "java.lang.Double":
			return newBoxed(virtualMachine, (ClassType) varType, virtualMachine.mirrorOf(Double.parseDouble(trimmed)),
					threadReference);
		case "java.lang.Float":
			return newBoxed(virtualMachine, (ClassType) varType, virtualMachine.mirrorOf(Float.parseFloat(trimmed)),
					threadReference);
		case "java.lang.Character":
			char c = trimmed.length() == 1 ? trimmed.charAt(0) : trimmed.charAt(1);
			return newBoxed(virtualMachine, (ClassType) varType, virtualMachine.mirrorOf(c), threadReference);
		}
		return null;
	}
	// ====================================================
	// Helper methods
	// ====================================================

	private static Value nullJdiValue(VirtualMachine virtualMachine, Type type) {
		if (type instanceof PrimitiveType)
			throw new RuntimeException("Cannot assign null to primitive " + type.name());
		return virtualMachine.mirrorOf(null);
	}

	/**
	 * Creates a boxed value using ClassType.newInstance(...), e.g., new
	 * Integer(intValue)
	 */
	private static ObjectReference newBoxed(VirtualMachine virtualMachine, ClassType classType, Value primitive,
			ThreadReference thread) {
		List<Method> methods = classType.methods();
		for (Method method : methods) {
			if (method.isConstructor()) {
				List<Type> args = null;
				try {
					args = method.argumentTypes();
				} catch (ClassNotLoadedException e) {
					e.printStackTrace();
				}
				if (Objects.nonNull(args) && args.size() == 1) {
					try {
						return classType.newInstance(thread, method, List.of(primitive),
								ObjectReference.INVOKE_SINGLE_THREADED);
					} catch (Exception e) {
						throw new RuntimeException("Error creating boxed " + classType.name(), e);
					}
				}
			}
		}
		throw new RuntimeException("No suitable constructor found for boxed type: " + classType.name());
	}

	/**
	 * Converts a JDI value into its string representation.
	 *
	 * <p>
	 * Returns {@code "null"} if the supplied value is {@code null}; otherwise,
	 * delegates to the value's {@link Value#toString()} method.
	 * </p>
	 *
	 * @param value the JDI value to convert
	 * @return the string representation of the value, or {@code "null"} if the
	 *         supplied value is {@code null}
	 */
	public static String valueToString(Value value) {
		return Objects.isNull(value) ? "null" : value.toString();
	}

	/**
	 * Converts the textual arguments supplied for a method invocation into a list
	 * of corresponding JDI values.
	 *
	 * @param virtualMachine            the virtual machine in which the method is
	 *                                  invoked
	 * @param userInvokedMethodEventDTO the event containing the method invocation
	 *                                  data and argument text
	 * @return the parsed method arguments as JDI values
	 */
	// Reserved for method invocation feature planned for version 3.
	public static List<Value> parseArguments(VirtualMachine virtualMachine,
			UserInvokedMethodEventDTO userInvokedMethodEventDTO) {
		List<Value> values = new ArrayList<>();
		String argsText = userInvokedMethodEventDTO.getArgumentsText().trim();
		// Remove parentheses if method specified as method(arg1, arg2)
		int start = argsText.indexOf('(');
		int end = argsText.lastIndexOf(')');
		if (start >= 0 && end > start) {
			argsText = argsText.substring(start + 1, end).trim();
		}
		if (argsText.isEmpty())
			return values;
		String[] argStrings = argsText.split("\\s*,\\s*");
		List<TargetApplicationMethodParameterDTO> params = userInvokedMethodEventDTO.getMethod().getParameters();
		if (argStrings.length != params.size()) {
			throw new IllegalArgumentException("Argument count does not match method parameter count");
		}
		for (int i = 0; i < params.size(); i++) {
			TargetApplicationMethodParameterDTO param = params.get(i);
			String argStr = argStrings[i].trim();
			String typeName = param.getTypeName();
			// Remove quotes for strings
			if ((argStr.startsWith("\"") && argStr.endsWith("\""))
					|| (argStr.startsWith("'") && argStr.endsWith("'"))) {
				argStr = argStr.substring(1, argStr.length() - 1);
			}
			Value value;
			try {
				value = convertStringToValue(argStr, typeName, virtualMachine);
			} catch (Exception e) {
				e.printStackTrace();
				throw new IllegalArgumentException("Error converting argument '" + argStr + "' to type " + typeName, e);
			}
			values.add(value);
		}
		return values;
	}

	private static Value convertStringToValue(String argument, String typeName, VirtualMachine virtualMachine)
			throws Exception {
		switch (typeName) {
		case "int":
			return virtualMachine.mirrorOf(Integer.parseInt(argument));
		case "boolean":
			return virtualMachine.mirrorOf(Boolean.parseBoolean(argument));
		case "long":
			return virtualMachine.mirrorOf(Long.parseLong(argument));
		case "double":
			return virtualMachine.mirrorOf(Double.parseDouble(argument));
		case "float":
			return virtualMachine.mirrorOf(Float.parseFloat(argument));
		case "short":
			return virtualMachine.mirrorOf(Short.parseShort(argument));
		case "byte":
			return virtualMachine.mirrorOf(Byte.parseByte(argument));
		case "char":
			if (argument.length() != 1)
				throw new IllegalArgumentException("Invalid char argument: " + argument);
			return virtualMachine.mirrorOf(argument.charAt(0));
		case "java.lang.String":
			return virtualMachine.mirrorOf(argument);
		default:
			List<ReferenceType> classes = virtualMachine.classesByName(typeName);
			if (classes.isEmpty())
				throw new ClassNotLoadedException(typeName, "Class not found in target application");
			ReferenceType refType = classes.get(0);
			if (!(refType instanceof ClassType))
				throw new IllegalArgumentException("Type is not a class: " + typeName);
			ClassType classType = (ClassType) refType;
			Method constructor = classType.concreteMethodByName("<init>", "()V");
			if (Objects.isNull(constructor))
				throw new IllegalArgumentException("No no-args constructor for " + typeName);
			return classType.newInstance(virtualMachine.allThreads().get(0), constructor, List.of(),
					ClassType.INVOKE_SINGLE_THREADED);
		}
	}

	/**
	 * Retrieves the current call stack of the specified thread and converts its
	 * frames into method call DTOs.
	 *
	 * @param threadReference the thread whose stack is to be retrieved
	 * @return the list of method call DTOs, ordered from the oldest call to the
	 *         newest; contains an error entry if the stack cannot be retrieved
	 */
	public static List<MethodCallInStackDTO> compileStackInfo(ThreadReference threadReference) {
		List<StackFrame> frames = Collections.emptyList();
		List<MethodCallInStackDTO> calls = new ArrayList<>();
		try {
			frames = threadReference.frames();
		} catch (IncompatibleThreadStateException e) {
			e.printStackTrace();
			return List.of(new MethodCallInStackDTO("Cannot get frames: " + e.getMessage(), "", ""));
		}
		for (int i = 0; i < frames.size(); i++) {
			StackFrame frame = frames.get(i);
			if (Objects.isNull(frame))
				continue;
			try {
				Location location = frame.location();
				if (Objects.nonNull(location)) {
					String className = Objects.nonNull(location.declaringType()) ? location.declaringType().name()
							: "Unknown";
					String methodName = Objects.nonNull(location.method()) ? location.method().name() : "unknown";
					int line = location.lineNumber();
					String sourceInfo;
					try {
						sourceInfo = location.sourceName() + ":" + line;
					} catch (AbsentInformationException aie) {
						sourceInfo = "Unknown:" + line;
					}
					calls.add(new MethodCallInStackDTO(className, methodName, sourceInfo));
				}
			} catch (Exception e) {
				e.printStackTrace();
				calls.add(new MethodCallInStackDTO("<error retrieving frame>", "", ""));
			}
		}
		Collections.reverse(calls);
		return calls;
	}

	/**
	 * Retrieves the instance fields and their current values from the specified
	 * stack frame's {@code this} object.
	 *
	 * @param frame the stack frame to inspect
	 * @return a map of instance fields and their values, or an empty map if the
	 *         frame has no {@code this} object or the values cannot be retrieved
	 */
	public static Map<Field, Value> compileFields(StackFrame frame) {
		Map<Field, Value> fields = Collections.emptyMap();
		try {
			if (Objects.nonNull(frame.thisObject())) {
				fields = frame.thisObject().getValues(frame.thisObject().referenceType().fields());
			}
		} catch (Exception ignored) {
		}
		return fields;
	}

	/**
	 * Retrieves the visible local variables and their current values from the
	 * specified stack frame.
	 *
	 * @param frame the stack frame to inspect
	 * @return a map of local variables and their values, or an empty map if the
	 *         required debug information is unavailable
	 */
	public static Map<LocalVariable, Value> compileLocalVariables(StackFrame frame) {
		Map<LocalVariable, Value> localVariables = Collections.emptyMap();
		try {
			localVariables = frame.getValues(frame.visibleVariables()).entrySet().stream()
					.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
		} catch (AbsentInformationException e) {
			System.err.println("No debug info: " + e.getMessage());
		} catch (com.sun.jdi.InvalidStackFrameException e) {
			System.err.println("Cannot read variables: " + e.getMessage());
		}
		return localVariables;
	}

	/**
	 * Determines whether the specified object is a Java collection or map.
	 *
	 * @param object the object to examine
	 * @return {@code true} if the object is a {@link Collection} or {@link Map};
	 *         {@code false} otherwise
	 */
	public static boolean isStandardJavaCollection(Object object) {
		if (Objects.isNull(object))
			return false;
		return object instanceof java.util.Collection || object instanceof java.util.Map;
	}

	/**
	 * Determines the universal element type corresponding to the supplied JDI
	 * element.
	 *
	 * @param jdiElement the JDI element to examine
	 * @return the corresponding universal element type, {@code UNKNOWN} for
	 *         unsupported elements, or {@code null} if the argument is {@code null}
	 */
	public static UniversalElementRepresentation.UniversalElementType determineUniversalElementType(Object jdiElement) {
		if (jdiElement == null) {
			return null;
		}
		// ---------- Types ----------
		if (jdiElement instanceof com.sun.jdi.InterfaceType) {
			return UniversalElementRepresentation.UniversalElementType.INTERFACE;
		}
		if (jdiElement instanceof com.sun.jdi.ClassType classType) {
			if (classType.isEnum()) {
				return UniversalElementRepresentation.UniversalElementType.ENUM;
			}
			return UniversalElementRepresentation.UniversalElementType.CLASS;
		}
		// ---------- Fields ----------
		if (jdiElement instanceof com.sun.jdi.Field) {
			return UniversalElementRepresentation.UniversalElementType.FIELD;
		}
		// ---------- Methods ----------
		if (jdiElement instanceof com.sun.jdi.Method) {
			return UniversalElementRepresentation.UniversalElementType.METHOD;
		}
		// ---------- Local variables ----------
		if (jdiElement instanceof com.sun.jdi.LocalVariable) {
			return UniversalElementRepresentation.UniversalElementType.LOCAL_VARIABLE;
		}
		return UniversalElementRepresentation.UniversalElementType.UNKNOWN;
	}

	/**
	 * Extracts a simple class name from a fully qualified class name. For nested
	 * classes, returns the portion following the last {@code $} character.
	 *
	 * @param fullQualifiedName the fully qualified class name
	 * @return the extracted simple name, or an empty string for {@code null} or
	 *         blank input
	 */
	public static String extractSimpleName(String fullQualifiedName) {
		if (fullQualifiedName == null || fullQualifiedName.isBlank()) {
			return "";
		}
		int lastDot = fullQualifiedName.lastIndexOf('.');
		String name = (lastDot >= 0) ? fullQualifiedName.substring(lastDot + 1) : fullQualifiedName;
		// For inner and anonymous classes: Outer$Inner → Inner
		int lastDollar = name.lastIndexOf('$');
		if (lastDollar >= 0 && lastDollar < name.length() - 1) {
			name = name.substring(lastDollar + 1);
		}
		return name;
	}

	/**
	 * Determines the value category of the supplied JDI value. Distinguishes
	 * primitive values, arrays, strings, wrapper objects, maps, collections, user
	 * objects, and null values.
	 *
	 * @param value the JDI value to classify
	 * @return the corresponding value category
	 */
	public static ValueCategory determineValueCategory(Value value) {
		if (value == null) {
			return ValueCategory.NULL;
		}
		// ---------- Primitive ----------
		if (value instanceof com.sun.jdi.PrimitiveValue) {
			return ValueCategory.PRIMITIVE;
		}
		// ---------- Array ----------
		if (value instanceof com.sun.jdi.ArrayReference) {
			return ValueCategory.ARRAY;
		}
		if (!(value instanceof com.sun.jdi.ObjectReference objectReference)) {
			return ValueCategory.NOT_SPECIFIED;
		}
		ReferenceType referenceType = objectReference.referenceType();
		String typeName = referenceType.name();
		// ---------- String ----------
		if ("java.lang.String".equals(typeName)) {
			return ValueCategory.STRING;
		}
		// ---------- Wrapper types (strict) ----------
		switch (typeName) {
		case "java.lang.Integer":
		case "java.lang.Long":
		case "java.lang.Double":
		case "java.lang.Float":
		case "java.lang.Boolean":
		case "java.lang.Character":
		case "java.lang.Byte":
		case "java.lang.Short":
			return ValueCategory.WRAPPER;
		}
		// ---------- Map ----------
		if (implementsInterface(referenceType, "java.util.Map")) {
			return ValueCategory.MAP;
		}
		// ---------- Collection ----------
		if (implementsInterface(referenceType, "java.util.Collection")) {
			return ValueCategory.COLLECTION;
		}
		// ---------- User object ----------
		return ValueCategory.USER_OBJECT;
	}

	/**
	 * Converts a JDI value into a readable string representation. Strings are
	 * returned as their actual contents, while object references use their default
	 * JDI representation.
	 *
	 * @param value the value to convert
	 * @return the readable representation, {@code "null"} for a null value, or
	 *         {@code "<error>"} if conversion fails
	 */
	public static String getLocalVariableValueAsString(Value value) {
		try {
			if (value == null)
				return "null";
			// ---------- Primitive ----------
			if (value instanceof PrimitiveValue pv) {
				return pv.toString();
			}
			// ---------- String ----------
			if (value instanceof StringReference sr) {
				return sr.value();
			}
			// ---------- Object ----------
			if (value instanceof ObjectReference objRef) {
				return objRef.toString(); // Default object representation.
			}
			return value.toString();
		} catch (Exception e) {
			return "<error>";
		}
	}

	/**
	 * Retrieves object references from an iterable object by invoking its iterator
	 * methods in the target application.
	 *
	 * <p>
	 * Only elements represented by JDI {@link ObjectReference} instances are
	 * included in the resulting list. Primitive values and {@code null} elements
	 * are not included.
	 * </p>
	 *
	 * @param objRef          the object reference to inspect
	 * @param breakpointEvent the breakpoint event providing the suspended thread
	 * @return the retrieved object references; an empty list if the object is not
	 *         iterable or retrieval fails
	 */
	public static List<ObjectReference> getCollectionElements(ObjectReference objRef, BreakpointEvent breakpointEvent) {
		List<ObjectReference> result = new ArrayList<>();
		if (objRef == null || breakpointEvent == null) {
			return result;
		}
		ReferenceType refType = objRef.referenceType();
		if (!(refType instanceof ClassType classType)) {
			return result;
		}
		boolean isIterable = classType.allInterfaces().stream()
				.anyMatch(iface -> "java.lang.Iterable".equals(iface.name()));
		if (!isIterable) {
			return result;
		}
		ThreadReference thread = breakpointEvent.thread();
		try {
			Method iteratorMethod = classType.concreteMethodByName("iterator", "()Ljava/util/Iterator;");
			if (iteratorMethod == null) {
				return result;
			}
			Value iteratorValue = objRef.invokeMethod(thread, iteratorMethod, Collections.emptyList(),
					ObjectReference.INVOKE_SINGLE_THREADED);
			if (!(iteratorValue instanceof ObjectReference iterator)) {
				return result;
			}
			if (!(iterator.referenceType() instanceof ClassType iteratorType)) {
				return result;
			}
			Method hasNextMethod = iteratorType.concreteMethodByName("hasNext", "()Z");
			Method nextMethod = iteratorType.concreteMethodByName("next", "()Ljava/lang/Object;");
			if (hasNextMethod == null || nextMethod == null) {
				return result;
			}
			while (true) {
				Value hasNextValue = iterator.invokeMethod(thread, hasNextMethod, Collections.emptyList(),
						ObjectReference.INVOKE_SINGLE_THREADED);
				if (!(hasNextValue instanceof BooleanValue booleanValue)) {
					break;
				}
				if (!booleanValue.value()) {
					break;
				}
				Value elementValue = iterator.invokeMethod(thread, nextMethod, Collections.emptyList(),
						ObjectReference.INVOKE_SINGLE_THREADED);
				if (elementValue instanceof ObjectReference elementObject) {
					result.add(elementObject);
				}
			}
		} catch (Exception ignored) {
		}
		return result;
	}

	/**
	 * Checks whether the type implements the specified interface, including
	 * interfaces inherited from superclasses.
	 */
	private static boolean implementsInterface(ReferenceType refType, String interfaceName) {
		try {
			for (Field iType : refType.allFields()) {
				if (iType.name().equals(interfaceName)) {
					return true;
				}
			}
			ClassType superClass = refType instanceof ClassType c ? c.superclass() : null;
			while (superClass != null) {
				for (InterfaceType iType : superClass.allInterfaces()) {
					if (iType.name().equals(interfaceName))
						return true;
				}
				superClass = superClass.superclass();
			}
		} catch (Exception ignored) {
		}
		return false;
	}

	/**
	 * Wraps a JDI value as an object reference when possible. Existing object and
	 * array references are returned directly. For supported class types, attempts
	 * to create a new instance using a no-argument constructor.
	 *
	 * @param val the JDI value to wrap
	 * @return the resulting object reference, or {@code null} if wrapping fails
	 */
	public static ObjectReference wrapValueAsObjectReference(Value val) {
		if (val == null) {
			return null;
		}
		// 1. Return the value directly if it is already an ObjectReference.
		if (val instanceof ObjectReference objRef) {
			return objRef;
		}
		// 2. ArrayReference extends ObjectReference.
		if (val instanceof ArrayReference arrayRef) {
			return arrayRef;
		}
		// 3. Handle collection objects wrapped in an internal wrapper.
		Type type = val.type();
		if (type instanceof ReferenceType refType) {
			try {
				// Attempt to cast to ClassType and create an ObjectReference.
				if (refType instanceof ClassType classType) {
					// Use the first virtual machine thread to create an instance.
					VirtualMachine vm = classType.virtualMachine();
					return classType.newInstance(vm.allThreads().get(0),
							classType.concreteMethodByName("<init>", "()V"), java.util.Collections.emptyList(),
							ClassType.INVOKE_SINGLE_THREADED);
				}
			} catch (Exception ignored) {
				// If creation fails, simply return null.
				return null;
			}
		}
		return null;
	}

	/**
	 * Determines the size of an array, collection, or map in the target
	 * application. Attempts to retrieve the size from an array length, an internal
	 * {@code size} field, a {@code size()} method, or known internal array fields.
	 *
	 * @param instance        the object reference to inspect
	 * @param breakpointEvent the breakpoint event providing the suspended thread
	 * @return the determined size, or {@code -1} if it cannot be determined
	 */
	public static int getCollectionSize(ObjectReference instance, BreakpointEvent breakpointEvent) {
		if (instance == null)
			return -1;
		// ===== Array =====
		if (instance instanceof ArrayReference arrayRef) {
			return arrayRef.length();
		}
		ReferenceType refType = instance.referenceType();
		if (!(refType instanceof ClassType classType))
			return -1;
		// ===== Attempt to get the size through the "size" field =====
		// For standard mutable collections.
		Field sizeField = refType.fieldByName("size");
		if (sizeField != null) {
			Value sizeValue = instance.getValue(sizeField);
			if (sizeValue instanceof IntegerValue intVal) {
				return intVal.value();
			}
		}
		// ===== Attempt to get the size through the size() method =====
		Method sizeMethod = classType.concreteMethodByName("size", "()I");
		if (sizeMethod != null && breakpointEvent.thread() != null) {
			try {
				// Wrap the call to protect against JDI errors.
				Value result = instance.invokeMethod(breakpointEvent.thread(), sizeMethod, Collections.emptyList(),
						ObjectReference.INVOKE_SINGLE_THREADED);
				if (result instanceof IntegerValue intVal) {
					return intVal.value();
				}
			} catch (Exception e) {
			}
		}
		// ===== Check known immutable collections (Java 9+) through internal fields
		// =====
		List<String> knownFields = Arrays.asList("a", "table", "elements"); // Possible internal array fields.
		for (String fieldName : knownFields) {
			Field field = refType.fieldByName(fieldName);
			if (field != null) {
				Value value = instance.getValue(field);
				if (value instanceof ArrayReference innerArray) {
					return innerArray.length();
				}
			}
		}
		// Return -1 if the size could not be determined.
		return -1;
	}

	/**
	 * Determines the runtime type and element types of a collection or map. For
	 * maps, attempts to identify the key and value types using an entry. For
	 * iterable collections, attempts to identify the element type.
	 *
	 * @param instance        the collection or map object reference
	 * @param breakpointEvent the breakpoint event providing the suspended thread
	 * @return a triplet containing the collection type and its parameter types; an
	 *         empty triplet if the type cannot be determined
	 */
	public static TripletDTO<String, String, String> determinCollectionType(ObjectReference instance,
			BreakpointEvent breakpointEvent) {
		if (Objects.isNull(instance) || Objects.isNull(breakpointEvent))
			return TripletDTO.of(N_A, N_A, N_A);
		String collectionType = N_A;
		String collectionFirstParameter = N_A;
		String collectionSecondParameter = null;
		// Check that this is a class, not an interface.
		ReferenceType refType = instance.referenceType();
		if (refType instanceof ClassType classType) {
			// Get all interfaces implemented by this class, including inherited ones.
			List<InterfaceType> interfaces = classType.allInterfaces();
			for (InterfaceType iface : interfaces) {
				if (iface.name().equals("java.util.Map")) {
					collectionType = refType.name();
					collectionSecondParameter = N_A;
					ThreadReference thread = breakpointEvent.thread();
					ClassType mapType = (ClassType) instance.referenceType();
					Method entrySetMethod = mapType.concreteMethodByName("entrySet", "()Ljava/util/Set;");
					ObjectReference entrySet;
					try {
						entrySet = (ObjectReference) instance.invokeMethod(breakpointEvent.thread(), entrySetMethod,
								Collections.emptyList(), ObjectReference.INVOKE_SINGLE_THREADED);
						ClassType setType = (ClassType) entrySet.referenceType();
						Method iteratorMethod = setType.concreteMethodByName("iterator", "()Ljava/util/Iterator;");
						ObjectReference iterator = (ObjectReference) entrySet.invokeMethod(thread, iteratorMethod,
								Collections.emptyList(), ObjectReference.INVOKE_SINGLE_THREADED);
						ClassType iteratorType = (ClassType) iterator.referenceType();
						Method hasNextMethod = iteratorType.concreteMethodByName("hasNext", "()Z");
						Method nextMethod = iteratorType.concreteMethodByName("next", "()Ljava/lang/Object;");
						boolean keyTypeFound = false;
						boolean valueTypeFound = false;
						while (true) {
							BooleanValue hasNext = (BooleanValue) iterator.invokeMethod(thread, hasNextMethod,
									Collections.emptyList(), ObjectReference.INVOKE_SINGLE_THREADED);
							if (!hasNext.value()) {
								break;
							}
							ObjectReference entry = (ObjectReference) iterator.invokeMethod(thread, nextMethod,
									Collections.emptyList(), ObjectReference.INVOKE_SINGLE_THREADED);
							ClassType entryType = (ClassType) entry.referenceType();
							Method getKeyMethod = entryType.concreteMethodByName("getKey", "()Ljava/lang/Object;");
							Method getValueMethod = entryType.concreteMethodByName("getValue", "()Ljava/lang/Object;");
							Value key = entry.invokeMethod(thread, getKeyMethod, Collections.emptyList(),
									ObjectReference.INVOKE_SINGLE_THREADED);
							Value value = entry.invokeMethod(thread, getValueMethod, Collections.emptyList(),
									ObjectReference.INVOKE_SINGLE_THREADED);
							if (key != null && !keyTypeFound) {
								collectionFirstParameter = key.type().name();
								keyTypeFound = true;
							}
							if (value != null && !valueTypeFound) {
								collectionSecondParameter = value.type().name();
								valueTypeFound = true;
							}
							if (keyTypeFound && valueTypeFound) {
								break;
							}
						}
						return TripletDTO.of(collectionType, collectionFirstParameter, collectionSecondParameter);
					} catch (Exception e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				} else if (iface.name().equals("java.lang.Iterable")) {
					ClassType mapType = (ClassType) instance.referenceType();
					Method iteratorMethod = mapType.concreteMethodByName("iterator", "()Ljava/util/Iterator;");
					try {
						ObjectReference iterator = (ObjectReference) instance.invokeMethod(breakpointEvent.thread(),
								iteratorMethod, Collections.emptyList(), ObjectReference.INVOKE_SINGLE_THREADED);
						ClassType iteratorType = (ClassType) iterator.referenceType();
						collectionType = refType.name();
						String[] parts = instance.toString().split(" ");
						if (parts.length > 2)
							collectionType = parts[2];
						Method nextMethod = iteratorType.concreteMethodByName("next", "()Ljava/lang/Object;");
						Method hasNextMethod = iteratorType.concreteMethodByName("hasNext", "()Z");
						while (true) {
							Value resultHasNext = iterator.invokeMethod(breakpointEvent.thread(), hasNextMethod,
									Collections.emptyList(), ObjectReference.INVOKE_SINGLE_THREADED);
							if (!(resultHasNext instanceof BooleanValue bool) || !bool.value()) {
								break;
							}
							Value element = iterator.invokeMethod(breakpointEvent.thread(), nextMethod,
									Collections.emptyList(), ObjectReference.INVOKE_SINGLE_THREADED);
							if (element != null) {
								collectionFirstParameter = element.type().name();
								break;
							}
						}
						return TripletDTO.of(collectionType, collectionFirstParameter, collectionSecondParameter);
					} catch (InvocationException e) {
						SimpleDebuggerLogger
								.error("Exception occurred in target application during collection inspection", e);
						SimpleDebuggerLogger.error("Target exception type: " + e.exception().referenceType().name(), e);
					} catch (VMDisconnectedException e) {
						throw e;
					} catch (Exception e) {
						SimpleDebuggerLogger.error("Failed to determine collection type", e);
					}
				}
			}
		}
		return TripletDTO.empty();
	}

	/**
	 * Iterates through an iterable object and retrieves its elements as JDI values.
	 *
	 * @param instance        the iterable object reference
	 * @param breakpointEvent the breakpoint event providing the suspended thread
	 * @return the retrieved values; an empty list if the object is not iterable or
	 *         its elements cannot be retrieved
	 */
	public static List<Value> iterateThroughCollection(ObjectReference instance, BreakpointEvent breakpointEvent) {
		List<Value> result = new ArrayList<>();
		if (instance == null || breakpointEvent == null) {
			return result;
		}
		ReferenceType refType = instance.referenceType();
		if (!(refType instanceof ClassType classType)) {
			return result;
		}
		boolean isIterable = classType.allInterfaces().stream()
				.anyMatch(iface -> "java.lang.Iterable".equals(iface.name()));
		if (!isIterable) {
			return result;
		}
		ThreadReference thread = breakpointEvent.thread();
		try {
			Method iteratorMethod = classType.concreteMethodByName("iterator", "()Ljava/util/Iterator;");
			if (iteratorMethod == null) {
				return result;
			}
			Value iteratorValue = instance.invokeMethod(thread, iteratorMethod, Collections.emptyList(),
					ObjectReference.INVOKE_SINGLE_THREADED);
			if (!(iteratorValue instanceof ObjectReference iterator)) {
				return result;
			}
			if (!(iterator.referenceType() instanceof ClassType iteratorType)) {
				return result;
			}
			Method hasNextMethod = iteratorType.concreteMethodByName("hasNext", "()Z");
			Method nextMethod = iteratorType.concreteMethodByName("next", "()Ljava/lang/Object;");
			if (hasNextMethod == null || nextMethod == null) {
				return result;
			}
			while (true) {
				Value hasNextValue = iterator.invokeMethod(thread, hasNextMethod, Collections.emptyList(),
						ObjectReference.INVOKE_SINGLE_THREADED);
				if (!(hasNextValue instanceof BooleanValue booleanValue)) {
					break;
				}
				if (!booleanValue.value()) {
					break;
				}
				Value element = iterator.invokeMethod(thread, nextMethod, Collections.emptyList(),
						ObjectReference.INVOKE_SINGLE_THREADED);
				result.add(element);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}

	/**
	 * Builds a textual representation of a collection type and its generic
	 * parameters.
	 *
	 * @param tripletDTO the triplet containing the collection type and parameter
	 *                   types
	 * @return the formatted collection description, or an empty string if the
	 *         collection type is unavailable
	 */
	public static String compileCollectionDescription(TripletDTO<String, String, String> tripletDTO) {
		if (Objects.isNull(tripletDTO.getFirst()))
			return "";
		if (Objects.isNull(tripletDTO.getThird())) {
			return tripletDTO.getFirst() + "<" + tripletDTO.getSecond() + ">";
		} else {
			return tripletDTO.getFirst() + "<" + tripletDTO.getSecond() + ", " + tripletDTO.getThird() + ">";
		}
	}

	/**
	 * Converts an object reference into a readable string representation. Returns
	 * the actual value for strings and primitive wrapper objects, a brief
	 * description for collections and arrays, and the type name for other objects.
	 *
	 * @param objRef the object reference to convert
	 * @return the readable representation, {@code "null"} for a null reference, or
	 *         {@code "<error>"} if conversion fails
	 */
	public static String getObjectReferenceValueAsString(ObjectReference objRef) {
		if (objRef == null)
			return "null";
		try {
			ReferenceType refType = objRef.referenceType();
			String typeName = refType.name();
			// String
			if ("java.lang.String".equals(typeName) && objRef instanceof StringReference sRef) {
				return sRef.value();
			}
			// Primitive wrappers
			if (typeName.startsWith("java.lang.")
					&& List.of("Integer", "Long", "Short", "Byte", "Double", "Float", "Boolean", "Character")
							.contains(typeName.substring(10))) {
				Field valueField = refType.fieldByName("value");
				if (valueField != null) {
					Value val = objRef.getValue(valueField);
					return val != null ? val.toString() : "null";
				}
			}
			// Arrays
			if (objRef instanceof ArrayReference arrayRef) {
				return "Array[" + arrayRef.length() + "]";
			}
			// Collections
			if (implementsInterface(refType, "java.util.Collection")) {
				return "Collection[size=" + getCollectionSize(objRef) + "]";
			}
			// Map
			if (implementsInterface(refType, "java.util.Map")) {
				return "Map[size=" + getCollectionSize(objRef) + "]";
			}
			// Any other object
			return typeName;
		} catch (Exception e) {
			return "<error>";
		}
	}

	/**
	 * Determines the size of a collection by invoking its {@code size()} method in
	 * the target application.
	 *
	 * @param objRef the object reference whose collection size is retrieved
	 * @return the collection size, or {@code -1} if it cannot be determined
	 */
	public static int getCollectionSize(ObjectReference objRef) {
		try {
			Method sizeMethod = objRef.referenceType().methodsByName("size").stream().findFirst().orElse(null);
			if (sizeMethod != null) {
				Value sizeValue = objRef.invokeMethod(objRef.virtualMachine().allThreads().get(0), sizeMethod,
						List.of(), ObjectReference.INVOKE_SINGLE_THREADED);
				if (sizeValue instanceof PrimitiveValue pVal) {
					return Integer.parseInt(pVal.toString());
				}
			}
		} catch (Exception ignored) {
		}
		return -1;
	}

	/**
	 * Retrieves a comparable Java value from a supported object reference. Supports
	 * strings and the standard primitive wrapper classes.
	 *
	 * @param ref the object reference to convert
	 * @return the corresponding comparable value, or {@code null} if the reference
	 *         is null or its type is unsupported
	 */
	public static Comparable<?> getComparableValue(ObjectReference ref) {
		if (ref == null)
			return null;
		ReferenceType refType = ref.referenceType();
		String typeName = refType.name();
		// ---------- String ----------
		if ("java.lang.String".equals(typeName)) {
			StringReference sRef = (StringReference) ref;
			return sRef.value();
		}
		// ---------- Wrapper ----------
		if (typeName.equals("java.lang.Integer")) {
			return ((IntegerValue) ref.getValue(refType.fieldByName("value"))).value();
		}
		if (typeName.equals("java.lang.Long")) {
			return ((LongValue) ref.getValue(refType.fieldByName("value"))).value();
		}
		if (typeName.equals("java.lang.Double")) {
			return ((DoubleValue) ref.getValue(refType.fieldByName("value"))).value();
		}
		if (typeName.equals("java.lang.Float")) {
			return ((FloatValue) ref.getValue(refType.fieldByName("value"))).value();
		}
		if (typeName.equals("java.lang.Boolean")) {
			return ((BooleanValue) ref.getValue(refType.fieldByName("value"))).value();
		}
		if (typeName.equals("java.lang.Character")) {
			return (char) ((CharValue) ref.getValue(refType.fieldByName("value"))).value();
		}
		if (typeName.equals("java.lang.Byte")) {
			return ((ByteValue) ref.getValue(refType.fieldByName("value"))).value();
		}
		if (typeName.equals("java.lang.Short")) {
			return ((ShortValue) ref.getValue(refType.fieldByName("value"))).value();
		}
		// ---------- Primitive fields (if ObjectReference refers to an object with a
		// single
		// value field) ----------
		// Can be extended if necessary.
		// ---------- Unknown object ----------
		return null;
	}

	/**
	 * Builds a readable method signature containing the declaring type, method
	 * name, and parameter type names.
	 *
	 * @param method the JDI method whose signature is to be formatted
	 * @return the readable method signature
	 */
	public static String toReadableSignature(com.sun.jdi.Method method) {
		StringBuilder sb = new StringBuilder();
		sb.append(method.declaringType().name());
		sb.append(".").append(method.name());
		sb.append("(");
		var args = method.argumentTypeNames();
		for (int i = 0; i < args.size(); i++) {
			sb.append(args.get(i));
			if (i < args.size() - 1) {
				sb.append(",");
			}
		}
		sb.append(")");
		return sb.toString();
	}

	/**
	 * Determines whether the specified object reference has the requested runtime
	 * type or implements an interface with that name, including inherited
	 * interfaces.
	 *
	 * @param objRef   the object reference to examine
	 * @param typeName the fully qualified class or interface name
	 * @return {@code true} if the object's runtime type or one of its implemented
	 *         interfaces matches the supplied name; {@code false} otherwise
	 */
	public static boolean isInstanceOf(ObjectReference objRef, String typeName) {
		if (objRef == null || typeName == null)
			return false;
		ReferenceType refType = objRef.referenceType();
		if (refType == null)
			return false;
		// Check whether the object itself has the required type.
		if (refType.name().equals(typeName))
			return true;
		// Check all interfaces implemented by the class.
		if (refType instanceof ClassType classType) {
			for (InterfaceType iface : classType.allInterfaces()) {
				if (iface.name().equals(typeName)) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Iterates through a map and retrieves its key-value pairs.
	 *
	 * @param instance        the map object reference
	 * @param breakpointEvent the breakpoint event providing the suspended thread
	 * @return a list of key-value entries; an empty list if the object is not a map
	 *         or its entries cannot be retrieved
	 */
	public static List<Map.Entry<Value, Value>> iterateThroughMap(ObjectReference instance,
			BreakpointEvent breakpointEvent) {
		List<Map.Entry<Value, Value>> result = new ArrayList<>();
		if (instance == null || breakpointEvent == null)
			return result;
		ReferenceType refType = instance.referenceType();
		if (!(refType instanceof ClassType classType))
			return result;
		boolean isMap = classType.allInterfaces().stream().anyMatch(iface -> "java.util.Map".equals(iface.name()));
		if (!isMap)
			return result;
		ThreadReference thread = breakpointEvent.thread();
		try {
			// Get keySet().
			Method keySetMethod = classType.concreteMethodByName("keySet", "()Ljava/util/Set;");
			if (keySetMethod == null)
				return result;
			Value keySetValue = instance.invokeMethod(thread, keySetMethod, Collections.emptyList(),
					ObjectReference.INVOKE_SINGLE_THREADED);
			if (!(keySetValue instanceof ObjectReference keySetRef))
				return result;
			ReferenceType keySetType = keySetRef.referenceType();
			if (!(keySetType instanceof ClassType keySetClass))
				return result;
			Method iteratorMethod = keySetClass.concreteMethodByName("iterator", "()Ljava/util/Iterator;");
			if (iteratorMethod == null)
				return result;
			Value iteratorValue = keySetRef.invokeMethod(thread, iteratorMethod, Collections.emptyList(),
					ObjectReference.INVOKE_SINGLE_THREADED);
			if (!(iteratorValue instanceof ObjectReference iterator))
				return result;
			ClassType iteratorType = (ClassType) iterator.referenceType();
			Method hasNextMethod = iteratorType.concreteMethodByName("hasNext", "()Z");
			Method nextMethod = iteratorType.concreteMethodByName("next", "()Ljava/lang/Object;");
			if (hasNextMethod == null || nextMethod == null)
				return result;
			// Iterate through the keys.
			while (true) {
				Value hasNextVal = iterator.invokeMethod(thread, hasNextMethod, Collections.emptyList(),
						ObjectReference.INVOKE_SINGLE_THREADED);
				if (!(hasNextVal instanceof BooleanValue bv) || !bv.value())
					break;
				Value key = iterator.invokeMethod(thread, nextMethod, Collections.emptyList(),
						ObjectReference.INVOKE_SINGLE_THREADED);
				Method getMethod = classType.concreteMethodByName("get", "(Ljava/lang/Object;)Ljava/lang/Object;");
				if (getMethod == null)
					continue;
				Value value = instance.invokeMethod(thread, getMethod, Collections.singletonList(key),
						ObjectReference.INVOKE_SINGLE_THREADED);
				result.add(new AbstractMap.SimpleEntry<>(key, value));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}

	/**
	 * Retrieves a page of key-value entries from a map in the target application.
	 * The entries are obtained from an array snapshot of the map's entry set.
	 *
	 * @param instance        the map object reference
	 * @param breakpointEvent the breakpoint event providing the suspended thread
	 * @param offset          the zero-based starting position
	 * @param limit           the maximum number of entries to retrieve
	 * @return the retrieved key-value entries; an empty list if the object is not a
	 *         map or its entries cannot be retrieved
	 */
	public static List<Map.Entry<Value, Value>> iterateThroughMap(ObjectReference instance,
			BreakpointEvent breakpointEvent, int offset, int limit) {
		List<Map.Entry<Value, Value>> result = new ArrayList<>();
		if (instance == null || breakpointEvent == null || limit <= 0)
			return result;
		ReferenceType refType = instance.referenceType();
		if (!(refType instanceof ClassType classType))
			return result;
		boolean isMap = classType.allInterfaces().stream().anyMatch(iface -> "java.util.Map".equals(iface.name()));
		if (!isMap)
			return result;
		ThreadReference thread = breakpointEvent.thread();
		try {
			// =========================================================
			// 1. entrySet() — 1 invoke
			// =========================================================
			Method entrySetMethod = classType.concreteMethodByName("entrySet", "()Ljava/util/Set;");
			if (entrySetMethod == null)
				return result;
			Value entrySetValue = instance.invokeMethod(thread, entrySetMethod, Collections.emptyList(),
					ObjectReference.INVOKE_SINGLE_THREADED);
			if (!(entrySetValue instanceof ObjectReference entrySetRef))
				return result;
			// =========================================================
			// 2. toArray() — 1 invoke (SNAPSHOT)
			// =========================================================
			ClassType setType = (ClassType) entrySetRef.referenceType();
			Method toArrayMethod = setType.concreteMethodByName("toArray", "()[Ljava/lang/Object;");
			if (toArrayMethod == null)
				return result;
			ArrayReference array = (ArrayReference) entrySetRef.invokeMethod(thread, toArrayMethod,
					Collections.emptyList(), ObjectReference.INVOKE_SINGLE_THREADED);
			List<Value> entries = array.getValues();
			if (entries == null || entries.isEmpty())
				return result;
			// =========================================================
			// 3. paging
			// =========================================================
			int start = Math.min(offset, entries.size());
			int end = Math.min(start + limit, entries.size());
			// =========================================================
			// 4. Cache entry methods (IMPORTANT — only once)
			// =========================================================
			Method getKeyMethod = null;
			Method getValueMethod = null;
			// Lazily obtain methods from the first element.
			for (int i = start; i < end; i++) {
				ObjectReference entryRef = (ObjectReference) entries.get(i);
				ClassType entryType = (ClassType) entryRef.referenceType();
				if (getKeyMethod == null) {
					getKeyMethod = entryType.concreteMethodByName("getKey", "()Ljava/lang/Object;");
				}
				if (getValueMethod == null) {
					getValueMethod = entryType.concreteMethodByName("getValue", "()Ljava/lang/Object;");
				}
				if (getKeyMethod == null || getValueMethod == null)
					return result;
				Value key = entryRef.invokeMethod(thread, getKeyMethod, Collections.emptyList(),
						ObjectReference.INVOKE_SINGLE_THREADED);
				Value value = entryRef.invokeMethod(thread, getValueMethod, Collections.emptyList(),
						ObjectReference.INVOKE_SINGLE_THREADED);
				result.add(new AbstractMap.SimpleEntry<>(key, value));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return result;
	}

	/**
	 * Creates a DTO representing a Map key or value.
	 *
	 * @param value  the JDI value representing the key or value
	 * @param parent the parent element representing the Map
	 * @param index  the index of the key-value pair
	 * @return the DTO representing the Map element
	 */
	public static InnerElementRepresentationDTO createInnerElementDTO(Value value,
			UniversalElementRepresentation parent, int index) {
		UniversalElementRepresentation uer;
		if (value instanceof ObjectReference objRef) {
			String type = objRef.referenceType().name();
			String valueText = type.startsWith("java.lang.") ? objRef.toString() : type;
			uer = UniversalElementRepresentation.builder().referenceType(objRef.referenceType()).objectReference(objRef)
					.elementName(valueText).elementType(UniversalElementType.MAP_ELEMENT).currentRole(CurrentRole.INNER)
					.value(DebugUtils.getObjectReferenceValueAsString(objRef))
					.valueCategory(DebugUtils.determineValueCategory(value)).uniqueId(java.util.UUID.randomUUID())
					.parentUniqueId(parent.getTag().getUniqueId()).level(parent.getLevel() + 1).build();
		} else {
			String valueText = value == null ? "null" : value.toString();
			uer = UniversalElementRepresentation.builder().elementName(valueText).value(valueText)
					.valueCategory(value == null ? ValueCategory.NULL : ValueCategory.PRIMITIVE)
					.uniqueId(java.util.UUID.randomUUID()).parentUniqueId(parent.getTag().getUniqueId())
					.level(parent.getLevel() + 1).build();
		}
		return InnerElementRepresentationDTO.InnerElementRepresentationDTOFactory.fromElement(uer);
	}

	/**
	 * Collects all descendant elements of the specified root DTO. Traverses the
	 * element hierarchy recursively and uses unique identifiers to prevent
	 * revisiting elements.
	 *
	 * @param rootDTO     the root element whose descendants are to be collected
	 * @param allElements the collection of available element representations
	 * @param dtoMap      the map associating element tags with their DTO
	 *                    representations; missing DTOs are created and added to
	 *                    this map
	 * @return a list of all collected descendants, excluding the root DTO
	 */
	public static List<InnerElementRepresentationDTO> collectAllChildrenDTO(InnerElementRepresentationDTO rootDTO,
			Collection<AbstractElementRepresentation> allElements, Map<Tag, InnerElementRepresentationDTO> dtoMap) {
		List<InnerElementRepresentationDTO> result = new ArrayList<>();
		Set<UUID> visited = new HashSet<>();
		collectRecursiveDTO(rootDTO, allElements, dtoMap, visited, result);
		return result;
	}

	private static void collectRecursiveDTO(InnerElementRepresentationDTO parentDTO,
			Collection<AbstractElementRepresentation> allElements, Map<Tag, InnerElementRepresentationDTO> dtoMap,
			Set<UUID> visited, List<InnerElementRepresentationDTO> result) {
		UUID parentId = parentDTO.getTag().getUniqueId();
		for (AbstractElementRepresentation element : allElements) {
			if (Objects.equals(element.getTag().getParentId(), parentId)) {
				UUID childId = element.getTag().getUniqueId();
				if (visited.contains(childId))
					continue; // Prevent infinite recursion.
				visited.add(childId);
				// Get the DTO from the map or create a new one.
				InnerElementRepresentationDTO childDTO = dtoMap.get(element.getTag());
				if (childDTO == null) {
					childDTO = InnerElementRepresentationDTO.InnerElementRepresentationDTOFactory.fromElement(element);
					dtoMap.put(element.getTag(), childDTO);
				}
				result.add(childDTO);
				// Recursively collect descendants.
				collectRecursiveDTO(childDTO, allElements, dtoMap, visited, result);
			}
		}
	}

	/**
	 * Builds a readable textual description of an inspected collection element.
	 *
	 * @param dto the DTO representing the collection element
	 * @return the formatted description containing the element name, identifier,
	 *         and available value information
	 */
	public static String buildCollectionText(InnerElementRepresentationDTO dto) {
		String value = dto.getValue();
		int comma = value.indexOf(',');
		int gt = value.indexOf('>');
		StringBuilder info = new StringBuilder();
		info.append("Inspect element:\n").append(GAP).append("name: ").append(dto.getElementName()).append("\n")
				.append(GAP).append("id = ").append(dto.getAdditionalInfo()).append("\n");
		if (comma != -1 && gt != -1) {
			info.append(GAP).append(value.substring(0, comma)).append("\n").append(GAP)
					.append(value.substring(comma + 2, gt + 1)).append("\n").append(GAP).append("instance: ")
					.append(value.substring(gt + 2));
		} else {
			info.append(GAP).append(value);
		}
		return info.toString();
	}

	/**
	 * Determines whether a method should be excluded from inspection. Constructors,
	 * static initializers, lambda methods, synthetic methods, bridge methods, and
	 * methods declared in {@code java.lang.Object} or packages beginning with
	 * {@code java.} are skipped.
	 *
	 * @param method the method to examine
	 * @return {@code true} if the method should be skipped; {@code false} otherwise
	 */
	public static boolean shouldSkipMethod(Method method) {
		String name = method.name();
		// Constructors and static initializers.
		if ("<init>".equals(name) || "<clinit>".equals(name)) {
			return true;
		}
		// Lambda methods.
		if (name.startsWith("lambda$")) {
			return true;
		}
		// Synthetic and bridge methods.
		if (method.isSynthetic() || method.isBridge()) {
			return true;
		}
		if (method.isSynthetic() || method.name().equals("<init>") || method.name().equals("<clinit>"))
			return true;
		if (method.declaringType().name().equals("java.lang.Object"))
			return true;
		if (method.declaringType().name().startsWith("java."))
			return true;
		return false;
	}
}