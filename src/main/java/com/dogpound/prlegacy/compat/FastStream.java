package com.dogpound.prlegacy.compat;

import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Minimal stand-in for covers1624 quack FastStream (only what the ported code uses). */
public final class FastStream<T> {
    private final Stream<T> s;
    private FastStream(Stream<T> s) { this.s = s; }
    public static <T> FastStream<T> of(Collection<T> c) { return new FastStream<>(c.stream()); }
    public static <T> FastStream<T> of(Iterable<T> c) { return new FastStream<>(java.util.stream.StreamSupport.stream(c.spliterator(), false)); }
    @SafeVarargs public static <T> FastStream<T> of(T... a) { return new FastStream<>(Arrays.stream(a)); }
    public <R> FastStream<R> map(java.util.function.Function<? super T, ? extends R> f) { return new FastStream<>(s.map(f)); }
    public FastStream<T> filter(java.util.function.Predicate<? super T> p) { return new FastStream<>(s.filter(p)); }
    public boolean anyMatch(java.util.function.Predicate<? super T> p) { return s.anyMatch(p); }
    public java.util.List<T> toList() { return s.collect(Collectors.toList()); }
    public Set<T> toSet() { return s.collect(Collectors.toSet()); }
}
