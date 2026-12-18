// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;
import java.util.function.BinaryOperator;
import java.util.function.Supplier;
import java.util.Collection;
import java.util.function.ToIntFunction;
import java.util.function.Function;
import com.google.common.base.Preconditions;
import java.util.Comparator;
import com.google.common.annotations.GwtIncompatible;
import java.util.stream.Collector;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
final class CollectCollectors
{
    private static final Collector<Object, ?, ImmutableList<Object>> TO_IMMUTABLE_LIST;
    private static final Collector<Object, ?, ImmutableSet<Object>> TO_IMMUTABLE_SET;
    @GwtIncompatible
    private static final Collector<Range<Comparable<?>>, ?, ImmutableRangeSet<Comparable<?>>> TO_IMMUTABLE_RANGE_SET;
    
    static <E> Collector<E, ?, ImmutableList<E>> toImmutableList() {
        return (Collector<E, ?, ImmutableList<E>>)CollectCollectors.TO_IMMUTABLE_LIST;
    }
    
    static <E> Collector<E, ?, ImmutableSet<E>> toImmutableSet() {
        return (Collector<E, ?, ImmutableSet<E>>)CollectCollectors.TO_IMMUTABLE_SET;
    }
    
    static <E> Collector<E, ?, ImmutableSortedSet<E>> toImmutableSortedSet(final Comparator<? super E> comparator) {
        Preconditions.checkNotNull(comparator);
        return (Collector<E, ?, ImmutableSortedSet<E>>)Collector.of(() -> new ImmutableSortedSet.Builder(comparator), ImmutableSortedSet.Builder::add, ImmutableSortedSet.Builder::combine, ImmutableSortedSet.Builder::build, new Collector.Characteristics[0]);
    }
    
    static <E extends Enum<E>> Collector<E, ?, ImmutableSet<E>> toImmutableEnumSet() {
        return CollectCollectors.EnumSetAccumulator.TO_IMMUTABLE_ENUM_SET;
    }
    
    private static <E extends Enum<E>> Collector<E, CollectCollectors.EnumSetAccumulator<E>, ImmutableSet<E>> toImmutableEnumSetGeneric() {
        return (Collector<E, CollectCollectors.EnumSetAccumulator<E>, ImmutableSet<E>>)Collector.of(() -> new CollectCollectors.EnumSetAccumulator((CollectCollectors.CollectCollectors$1)null), CollectCollectors.EnumSetAccumulator::add, CollectCollectors.EnumSetAccumulator::combine, CollectCollectors.EnumSetAccumulator::toImmutableSet, new Collector.Characteristics[] { Collector.Characteristics.UNORDERED });
    }
    
    @GwtIncompatible
    static <E extends Comparable<? super E>> Collector<Range<E>, ?, ImmutableRangeSet<E>> toImmutableRangeSet() {
        return (Collector<Range<E>, ?, ImmutableRangeSet<E>>)CollectCollectors.TO_IMMUTABLE_RANGE_SET;
    }
    
    static <T, E> Collector<T, ?, ImmutableMultiset<E>> toImmutableMultiset(final Function<? super T, ? extends E> elementFunction, final ToIntFunction<? super T> countFunction) {
        Preconditions.checkNotNull(elementFunction);
        Preconditions.checkNotNull(countFunction);
        return Collector.of((Supplier<?>)LinkedHashMultiset::create, (multiset, t) -> multiset.add(Preconditions.checkNotNull(elementFunction.apply(t)), countFunction.applyAsInt(t)), (multiset1, multiset2) -> {
            multiset1.addAll(multiset2);
            return multiset1;
        }, multiset -> ImmutableMultiset.copyFromEntries((Collection<? extends Multiset.Entry<?>>)multiset.entrySet()), new Collector.Characteristics[0]);
    }
    
    static <T, E, M extends Multiset<E>> Collector<T, ?, M> toMultiset(final Function<? super T, E> elementFunction, final ToIntFunction<? super T> countFunction, final Supplier<M> multisetSupplier) {
        Preconditions.checkNotNull(elementFunction);
        Preconditions.checkNotNull(countFunction);
        Preconditions.checkNotNull(multisetSupplier);
        return (Collector<T, ?, M>)Collector.of((Supplier<?>)multisetSupplier, (ms, t) -> ms.add(elementFunction.apply(t), countFunction.applyAsInt(t)), (ms1, ms2) -> {
            ms1.addAll(ms2);
            return ms1;
        }, new Collector.Characteristics[0]);
    }
    
    static <T, K, V> Collector<T, ?, ImmutableMap<K, V>> toImmutableMap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction) {
        Preconditions.checkNotNull(keyFunction);
        Preconditions.checkNotNull(valueFunction);
        return (Collector<T, ?, ImmutableMap<K, V>>)Collector.of(ImmutableMap.Builder::new, (builder, input) -> builder.put(keyFunction.apply(input), valueFunction.apply(input)), ImmutableMap.Builder::combine, ImmutableMap.Builder::buildOrThrow, new Collector.Characteristics[0]);
    }
    
    static <T, K, V> Collector<T, ?, ImmutableMap<K, V>> toImmutableMap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction, final BinaryOperator<V> mergeFunction) {
        Preconditions.checkNotNull(keyFunction);
        Preconditions.checkNotNull(valueFunction);
        Preconditions.checkNotNull(mergeFunction);
        return (Collector<T, ?, ImmutableMap<K, V>>)Collectors.collectingAndThen((Collector<T, ?, Map>)Collectors.toMap((Function<? super T, ?>)keyFunction, valueFunction, mergeFunction, (Supplier<R>)LinkedHashMap::new), ImmutableMap::copyOf);
    }
    
    static <T, K, V> Collector<T, ?, ImmutableSortedMap<K, V>> toImmutableSortedMap(final Comparator<? super K> comparator, final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction) {
        Preconditions.checkNotNull(comparator);
        Preconditions.checkNotNull(keyFunction);
        Preconditions.checkNotNull(valueFunction);
        return (Collector<T, ?, ImmutableSortedMap<K, V>>)Collector.of(() -> new ImmutableSortedMap.Builder(comparator), (builder, input) -> builder.put(keyFunction.apply(input), valueFunction.apply(input)), ImmutableSortedMap.Builder::combine, ImmutableSortedMap.Builder::buildOrThrow, Collector.Characteristics.UNORDERED);
    }
    
    static <T, K, V> Collector<T, ?, ImmutableSortedMap<K, V>> toImmutableSortedMap(final Comparator<? super K> comparator, final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction, final BinaryOperator<V> mergeFunction) {
        Preconditions.checkNotNull(comparator);
        Preconditions.checkNotNull(keyFunction);
        Preconditions.checkNotNull(valueFunction);
        Preconditions.checkNotNull(mergeFunction);
        return (Collector<T, ?, ImmutableSortedMap<K, V>>)Collectors.collectingAndThen((Collector<T, ?, SortedMap>)Collectors.toMap((Function<? super T, ?>)keyFunction, valueFunction, mergeFunction, () -> new TreeMap(comparator)), ImmutableSortedMap::copyOfSorted);
    }
    
    static <T, K, V> Collector<T, ?, ImmutableBiMap<K, V>> toImmutableBiMap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction) {
        Preconditions.checkNotNull(keyFunction);
        Preconditions.checkNotNull(valueFunction);
        return (Collector<T, ?, ImmutableBiMap<K, V>>)Collector.of(ImmutableBiMap.Builder::new, (builder, input) -> builder.put(keyFunction.apply(input), valueFunction.apply(input)), ImmutableBiMap.Builder::combine, ImmutableBiMap.Builder::buildOrThrow, new Collector.Characteristics[0]);
    }
    
    static <T, K extends Enum<K>, V> Collector<T, ?, ImmutableMap<K, V>> toImmutableEnumMap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction) {
        Preconditions.checkNotNull(keyFunction);
        Preconditions.checkNotNull(valueFunction);
        return (Collector<T, ?, ImmutableMap<K, V>>)Collector.of(() -> new CollectCollectors.EnumMapAccumulator((v1, v2) -> {
            new IllegalArgumentException("Multiple values for key: " + v1 + ", " + v2);
            throw;
        }), (accum, t) -> {
            final Enum key = keyFunction.apply(t);
            final Object newValue = valueFunction.apply(t);
            accum.put((Enum)Preconditions.checkNotNull(key, "Null key for input %s", t), Preconditions.checkNotNull(newValue, "Null value for input %s", t));
        }, CollectCollectors.EnumMapAccumulator::combine, CollectCollectors.EnumMapAccumulator::toImmutableMap, Collector.Characteristics.UNORDERED);
    }
    
    static <T, K extends Enum<K>, V> Collector<T, ?, ImmutableMap<K, V>> toImmutableEnumMap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction, final BinaryOperator<V> mergeFunction) {
        Preconditions.checkNotNull(keyFunction);
        Preconditions.checkNotNull(valueFunction);
        Preconditions.checkNotNull(mergeFunction);
        return (Collector<T, ?, ImmutableMap<K, V>>)Collector.of(() -> new CollectCollectors.EnumMapAccumulator(mergeFunction), (accum, t) -> {
            final Enum key = keyFunction.apply(t);
            final Object newValue = valueFunction.apply(t);
            accum.put((Enum)Preconditions.checkNotNull(key, "Null key for input %s", t), Preconditions.checkNotNull(newValue, "Null value for input %s", t));
        }, CollectCollectors.EnumMapAccumulator::combine, CollectCollectors.EnumMapAccumulator::toImmutableMap, new Collector.Characteristics[0]);
    }
    
    @GwtIncompatible
    static <T, K extends Comparable<? super K>, V> Collector<T, ?, ImmutableRangeMap<K, V>> toImmutableRangeMap(final Function<? super T, Range<K>> keyFunction, final Function<? super T, ? extends V> valueFunction) {
        Preconditions.checkNotNull(keyFunction);
        Preconditions.checkNotNull(valueFunction);
        return Collector.of(ImmutableRangeMap::builder, (builder, input) -> builder.put((Range)keyFunction.apply(input), valueFunction.apply(input)), ImmutableRangeMap.Builder::combine, ImmutableRangeMap.Builder::build, new Collector.Characteristics[0]);
    }
    
    static <T, K, V> Collector<T, ?, ImmutableListMultimap<K, V>> toImmutableListMultimap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction) {
        Preconditions.checkNotNull(keyFunction, (Object)"keyFunction");
        Preconditions.checkNotNull(valueFunction, (Object)"valueFunction");
        return (Collector<T, ?, ImmutableListMultimap<K, V>>)Collector.of(ImmutableListMultimap::builder, (builder, t) -> builder.put(keyFunction.apply(t), valueFunction.apply(t)), ImmutableListMultimap.Builder::combine, ImmutableListMultimap.Builder::build, new Collector.Characteristics[0]);
    }
    
    static <T, K, V> Collector<T, ?, ImmutableListMultimap<K, V>> flatteningToImmutableListMultimap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends Stream<? extends V>> valuesFunction) {
        Preconditions.checkNotNull(keyFunction);
        Preconditions.checkNotNull(valuesFunction);
        final Function<Object, Object> keyFunction2 = input -> Preconditions.checkNotNull(keyFunction.apply(input));
        final Function<Object, Stream> valueFunction = input -> valuesFunction.apply(input).peek(Preconditions::checkNotNull);
        final MultimapBuilder.ListMultimapBuilder arrayListValues = MultimapBuilder.linkedHashKeys().arrayListValues();
        Objects.requireNonNull(arrayListValues);
        return (Collector<T, ?, ImmutableListMultimap<K, V>>)Collectors.collectingAndThen((Collector<T, ?, Multimap>)flatteningToMultimap((Function<? super Object, ?>)keyFunction2, (Function<? super Object, ? extends Stream<?>>)valueFunction, (Supplier<R>)arrayListValues::build), ImmutableListMultimap::copyOf);
    }
    
    static <T, K, V> Collector<T, ?, ImmutableSetMultimap<K, V>> toImmutableSetMultimap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction) {
        Preconditions.checkNotNull(keyFunction, (Object)"keyFunction");
        Preconditions.checkNotNull(valueFunction, (Object)"valueFunction");
        return Collector.of(ImmutableSetMultimap::builder, (builder, t) -> builder.put(keyFunction.apply(t), valueFunction.apply(t)), ImmutableSetMultimap.Builder::combine, ImmutableSetMultimap.Builder::build, new Collector.Characteristics[0]);
    }
    
    static <T, K, V> Collector<T, ?, ImmutableSetMultimap<K, V>> flatteningToImmutableSetMultimap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends Stream<? extends V>> valuesFunction) {
        Preconditions.checkNotNull(keyFunction);
        Preconditions.checkNotNull(valuesFunction);
        final Function<Object, Object> keyFunction2 = input -> Preconditions.checkNotNull(keyFunction.apply(input));
        final Function<Object, Stream> valueFunction = input -> valuesFunction.apply(input).peek(Preconditions::checkNotNull);
        final MultimapBuilder.SetMultimapBuilder linkedHashSetValues = MultimapBuilder.linkedHashKeys().linkedHashSetValues();
        Objects.requireNonNull(linkedHashSetValues);
        return Collectors.collectingAndThen((Collector<T, ?, Multimap>)flatteningToMultimap((Function<? super Object, ?>)keyFunction2, (Function<? super Object, ? extends Stream<?>>)valueFunction, (Supplier<R>)linkedHashSetValues::build), ImmutableSetMultimap::copyOf);
    }
    
    static <T, K, V, M extends Multimap<K, V>> Collector<T, ?, M> toMultimap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends V> valueFunction, final Supplier<M> multimapSupplier) {
        Preconditions.checkNotNull(keyFunction);
        Preconditions.checkNotNull(valueFunction);
        Preconditions.checkNotNull(multimapSupplier);
        return (Collector<T, ?, M>)Collector.of((Supplier<?>)multimapSupplier, (multimap, input) -> multimap.put(keyFunction.apply(input), valueFunction.apply(input)), (multimap1, multimap2) -> {
            multimap1.putAll(multimap2);
            return multimap1;
        }, new Collector.Characteristics[0]);
    }
    
    static <T, K, V, M extends Multimap<K, V>> Collector<T, ?, M> flatteningToMultimap(final Function<? super T, ? extends K> keyFunction, final Function<? super T, ? extends Stream<? extends V>> valueFunction, final Supplier<M> multimapSupplier) {
        Preconditions.checkNotNull(keyFunction);
        Preconditions.checkNotNull(valueFunction);
        Preconditions.checkNotNull(multimapSupplier);
        return (Collector<T, ?, M>)Collector.of((Supplier<?>)multimapSupplier, (multimap, input) -> {
            final Object key = keyFunction.apply(input);
            final Collection<Object> valuesForKey = multimap.get(key);
            final Stream stream = valueFunction.apply(input);
            final Collection obj;
            Objects.requireNonNull(obj);
            stream.forEachOrdered(obj::add);
        }, (multimap1, multimap2) -> {
            multimap1.putAll(multimap2);
            return multimap1;
        }, new Collector.Characteristics[0]);
    }
    
    private CollectCollectors() {
    }
    
    static {
        TO_IMMUTABLE_LIST = Collector.of(ImmutableList::builder, ImmutableList.Builder::add, ImmutableList.Builder::combine, ImmutableList.Builder::build, new Collector.Characteristics[0]);
        TO_IMMUTABLE_SET = Collector.of(ImmutableSet::builder, ImmutableSet.Builder::add, ImmutableSet.Builder::combine, ImmutableSet.Builder::build, new Collector.Characteristics[0]);
        TO_IMMUTABLE_RANGE_SET = Collector.of(ImmutableRangeSet::builder, ImmutableRangeSet.Builder::add, ImmutableRangeSet.Builder::combine, ImmutableRangeSet.Builder::build, new Collector.Characteristics[0]);
    }
}
