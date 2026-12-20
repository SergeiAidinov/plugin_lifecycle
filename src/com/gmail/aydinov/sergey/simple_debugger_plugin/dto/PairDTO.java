package com.gmail.aydinov.sergey.simple_debugger_plugin.dto;

/**
 * Represents an immutable pair of two values.
 * <p>
 * Stores two values of potentially different types, accessible through
 * {@link #getFirst()} and {@link #getSecond()}. Instances are created using the
 * static factory method {@link #of(Object, Object)}.
 * </p>
 *
 * @param <A> the type of the first value
 * @param <B> the type of the second value
 *
 * @author Sergei Aidinov Email: <a href="mailto:sergey.aydinov@gmail.com">
 *         sergey.aydinov@gmail.com</a> <br>
 *         LinkedIn: <a href="https://www.linkedin.com/in/sergei-aidinov/">
 *         https://www.linkedin.com/in/sergei-aidinov/</a>
 * @since 1.0
 */
public class PairDTO<A, B> {
	private final A first;
	private final B second;

	private PairDTO(A first, B second) {
		super();
		this.first = first;
		this.second = second;
	}

	public A getFirst() {
		return first;
	}

	public B getSecond() {
		return second;
	}

	/**
	 * Creates a pair containing the specified values.
	 *
	 * @param <A>    the type of the first value
	 * @param <B>    the type of the second value
	 * @param first  the first value
	 * @param second the second value
	 * @return a new pair containing the specified values
	 */
	public static <A, B> PairDTO<A, B> of(A first, B second) {
		return new PairDTO<>(first, second);
	}
}
