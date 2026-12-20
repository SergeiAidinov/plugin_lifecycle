package com.gmail.aydinov.sergey.simple_debugger_plugin.dto;

/**
 * Represents an immutable triplet of three values.
 * <p>
 * Stores three values of potentially different types, accessible through
 * {@link #getFirst()}, {@link #getSecond()}, and {@link #getThird()}. Instances
 * can be created using the static factory method
 * {@link #of(Object, Object, Object)} or initialized with {@code null} values
 * using {@link #empty()}.
 * </p>
 *
 * @param <A> the type of the first value
 * @param <B> the type of the second value
 * @param <C> the type of the third value
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public class TripletDTO<A, B, C> {
	private final A first;
	private final B second;
	private final C third;

	private TripletDTO(A first, B second, C third) {
		this.first = first;
		this.second = second;
		this.third = third;
	}

	public A getFirst() {
		return first;
	}

	public B getSecond() {
		return second;
	}

	public C getThird() {
		return third;
	}

	/**
	 * Creates a triplet containing the specified values.
	 *
	 * @param <A>    the type of the first value
	 * @param <B>    the type of the second value
	 * @param <C>    the type of the third value
	 * @param first  the first value
	 * @param second the second value
	 * @param third  the third value
	 * @return a new triplet containing the specified values
	 */
	public static <A, B, C> TripletDTO<A, B, C> of(A first, B second, C third) {
		return new TripletDTO<>(first, second, third);
	}

	/**
	 * Creates an empty triplet with all three values set to {@code null}.
	 *
	 * @param <A> the type of the first value
	 * @param <B> the type of the second value
	 * @param <C> the type of the third value
	 * @return a new triplet containing three {@code null} values
	 */
	public static <A, B, C> TripletDTO<A, B, C> empty() {
		return new TripletDTO<>(null, null, null);
	}
}