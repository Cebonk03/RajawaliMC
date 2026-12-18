// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import com.google.j2objc.annotations.Weak;
import java.util.function.Consumer;
import java.util.Spliterators;
import com.google.errorprone.annotations.concurrent.LazyInit;
import java.util.function.BiConsumer;
import java.util.Spliterator;
import java.io.Serializable;
import com.google.common.base.Predicates;
import com.google.common.base.Predicate;
import com.google.common.base.Converter;
import java.util.AbstractMap;
import com.google.common.annotations.J2ktIncompatible;
import java.util.Enumeration;
import java.util.Objects;
import java.util.Properties;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import java.util.Collection;
import com.google.common.annotations.GwtIncompatible;
import java.util.NavigableMap;
import java.util.NavigableSet;
import java.util.SortedSet;
import java.util.Set;
import com.google.common.base.Equivalence;
import java.util.IdentityHashMap;
import com.google.common.base.Preconditions;
import java.util.Comparator;
import java.util.SortedMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.function.BinaryOperator;
import java.util.stream.Collector;
import java.util.EnumMap;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import com.google.common.base.Function;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
public final class Maps
{
    private Maps() {
    }
    
    static <K> Function<Map.Entry<K, ?>, K> keyFunction() {
        return (Function<Map.Entry<K, ?>, K>)Maps.EntryFunction.KEY;
    }
    
    static <V> Function<Map.Entry<?, V>, V> valueFunction() {
        return (Function<Map.Entry<?, V>, V>)Maps.EntryFunction.VALUE;
    }
    
    static <K, V> Iterator<K> keyIterator(final Iterator<Map.Entry<K, V>> entryIterator) {
        return new TransformedIterator<Map.Entry<K, V>, K>(entryIterator) {
            @ParametricNullness
            @Override
            K transform(final Map.Entry<K, V> entry) {
                return entry.getKey();
            }
        };
    }
    
    static <K, V> Iterator<V> valueIterator(final Iterator<Map.Entry<K, V>> entryIterator) {
        return (Iterator<V>)new Maps.Maps$2((Iterator)entryIterator);
    }
    
    public static <K extends Enum<K>, V> ImmutableMap<K, V> immutableEnumMap(final Map<K, ? extends V> map) {
        if (map instanceof ImmutableEnumMap) {
            final ImmutableEnumMap<K, V> result = (ImmutableEnumMap)map;
            return result;
        }
        final Iterator<? extends Map.Entry<K, ? extends V>> entryItr = map.entrySet().iterator();
        if (!entryItr.hasNext()) {
            return ImmutableMap.of();
        }
        final Map.Entry<K, ? extends V> entry1 = (Map.Entry<K, ? extends V>)entryItr.next();
        final K key1 = entry1.getKey();
        final V value1 = (V)entry1.getValue();
        CollectPreconditions.checkEntryNotNull(key1, value1);
        final EnumMap<K, V> enumMap = new EnumMap<K, V>((Map<K, ? extends V>)Collections.singletonMap(key1, value1));
        while (entryItr.hasNext()) {
            final Map.Entry<K, ? extends V> entry2 = (Map.Entry<K, ? extends V>)entryItr.next();
            final K key2 = entry2.getKey();
            final V value2 = (V)entry2.getValue();
            CollectPreconditions.checkEntryNotNull(key2, value2);
            enumMap.put(key2, value2);
        }
        return ImmutableEnumMap.asImmutable(enumMap);
    }
    
    public static <T, K extends Enum<K>, V> Collector<T, ?, ImmutableMap<K, V>> toImmutableEnumMap(final java.util.function.Function<? super T, ? extends K> keyFunction, final java.util.function.Function<? super T, ? extends V> valueFunction) {
        return CollectCollectors.toImmutableEnumMap(keyFunction, valueFunction);
    }
    
    public static <T, K extends Enum<K>, V> Collector<T, ?, ImmutableMap<K, V>> toImmutableEnumMap(final java.util.function.Function<? super T, ? extends K> keyFunction, final java.util.function.Function<? super T, ? extends V> valueFunction, final BinaryOperator<V> mergeFunction) {
        return CollectCollectors.toImmutableEnumMap(keyFunction, valueFunction, mergeFunction);
    }
    
    public static <K, V> HashMap<K, V> newHashMap() {
        return new HashMap<K, V>();
    }
    
    public static <K, V> HashMap<K, V> newHashMap(final Map<? extends K, ? extends V> map) {
        return new HashMap<K, V>(map);
    }
    
    public static <K, V> HashMap<K, V> newHashMapWithExpectedSize(final int expectedSize) {
        return new HashMap<K, V>(capacity(expectedSize));
    }
    
    static int capacity(final int expectedSize) {
        if (expectedSize < 3) {
            CollectPreconditions.checkNonnegative(expectedSize, "expectedSize");
            return expectedSize + 1;
        }
        if (expectedSize < 1073741824) {
            return (int)Math.ceil(expectedSize / 0.75);
        }
        return Integer.MAX_VALUE;
    }
    
    public static <K, V> LinkedHashMap<K, V> newLinkedHashMap() {
        return new LinkedHashMap<K, V>();
    }
    
    public static <K, V> LinkedHashMap<K, V> newLinkedHashMap(final Map<? extends K, ? extends V> map) {
        return new LinkedHashMap<K, V>(map);
    }
    
    public static <K, V> LinkedHashMap<K, V> newLinkedHashMapWithExpectedSize(final int expectedSize) {
        return new LinkedHashMap<K, V>(capacity(expectedSize));
    }
    
    public static <K, V> ConcurrentMap<K, V> newConcurrentMap() {
        return new ConcurrentHashMap<K, V>();
    }
    
    public static <K extends Comparable, V> TreeMap<K, V> newTreeMap() {
        return new TreeMap<K, V>();
    }
    
    public static <K, V> TreeMap<K, V> newTreeMap(final SortedMap<K, ? extends V> map) {
        return new TreeMap<K, V>(map);
    }
    
    public static <C, K extends C, V> TreeMap<K, V> newTreeMap(final Comparator<C> comparator) {
        return new TreeMap<K, V>(comparator);
    }
    
    public static <K extends Enum<K>, V> EnumMap<K, V> newEnumMap(final Class<K> type) {
        return new EnumMap<K, V>(Preconditions.checkNotNull(type));
    }
    
    public static <K extends Enum<K>, V> EnumMap<K, V> newEnumMap(final Map<K, ? extends V> map) {
        return new EnumMap<K, V>(map);
    }
    
    public static <K, V> IdentityHashMap<K, V> newIdentityHashMap() {
        return new IdentityHashMap<K, V>();
    }
    
    public static <K, V> MapDifference<K, V> difference(final Map<? extends K, ? extends V> left, final Map<? extends K, ? extends V> right) {
        if (left instanceof SortedMap) {
            final SortedMap<K, ? extends V> sortedLeft = (SortedMap)left;
            return (MapDifference<K, V>)difference((SortedMap<K, ?>)sortedLeft, (Map<? extends K, ?>)right);
        }
        return difference(left, right, (Equivalence<? super V>)Equivalence.equals());
    }
    
    public static <K, V> MapDifference<K, V> difference(final Map<? extends K, ? extends V> left, final Map<? extends K, ? extends V> right, final Equivalence<? super V> valueEquivalence) {
        Preconditions.checkNotNull(valueEquivalence);
        final Map<K, V> onlyOnLeft = new LinkedHashMap<K, V>();
        final Map<K, V> onlyOnRight = new LinkedHashMap<K, V>(right);
        final Map<K, V> onBoth = new LinkedHashMap<K, V>();
        final Map<K, MapDifference.ValueDifference<V>> differences = new LinkedHashMap<K, MapDifference.ValueDifference<V>>();
        doDifference(left, right, valueEquivalence, onlyOnLeft, onlyOnRight, onBoth, differences);
        return (MapDifference<K, V>)new Maps.MapDifferenceImpl((Map)onlyOnLeft, (Map)onlyOnRight, (Map)onBoth, (Map)differences);
    }
    
    public static <K, V> SortedMapDifference<K, V> difference(final SortedMap<K, ? extends V> left, final Map<? extends K, ? extends V> right) {
        Preconditions.checkNotNull(left);
        Preconditions.checkNotNull(right);
        final Comparator<? super K> comparator = orNaturalOrder((Comparator<? super Object>)left.comparator());
        final SortedMap<K, V> onlyOnLeft = (SortedMap<K, V>)newTreeMap(comparator);
        final SortedMap<K, V> onlyOnRight = (SortedMap<K, V>)newTreeMap(comparator);
        onlyOnRight.putAll((Map<?, ?>)right);
        final SortedMap<K, V> onBoth = (SortedMap<K, V>)newTreeMap(comparator);
        final SortedMap<K, MapDifference.ValueDifference<V>> differences = (SortedMap<K, MapDifference.ValueDifference<V>>)newTreeMap(comparator);
        doDifference((Map<? extends K, ? extends V>)left, right, Equivalence.equals(), onlyOnLeft, onlyOnRight, onBoth, differences);
        return (SortedMapDifference<K, V>)new Maps.SortedMapDifferenceImpl((SortedMap)onlyOnLeft, (SortedMap)onlyOnRight, (SortedMap)onBoth, (SortedMap)differences);
    }
    
    private static <K, V> void doDifference(final Map<? extends K, ? extends V> left, final Map<? extends K, ? extends V> right, final Equivalence<? super V> valueEquivalence, final Map<K, V> onlyOnLeft, final Map<K, V> onlyOnRight, final Map<K, V> onBoth, final Map<K, MapDifference.ValueDifference<V>> differences) {
        for (final Map.Entry<? extends K, ? extends V> entry : left.entrySet()) {
            final K leftKey = (K)entry.getKey();
            final V leftValue = (V)entry.getValue();
            if (right.containsKey(leftKey)) {
                final V rightValue = NullnessCasts.uncheckedCastNullableTToT(onlyOnRight.remove(leftKey));
                if (valueEquivalence.equivalent((Object)leftValue, (Object)rightValue)) {
                    onBoth.put(leftKey, leftValue);
                }
                else {
                    differences.put(leftKey, (MapDifference.ValueDifference<V>)Maps.ValueDifferenceImpl.create((Object)leftValue, (Object)rightValue));
                }
            }
            else {
                onlyOnLeft.put(leftKey, leftValue);
            }
        }
    }
    
    private static <K, V> Map<K, V> unmodifiableMap(final Map<K, ? extends V> map) {
        if (map instanceof SortedMap) {
            return (Map<K, V>)Collections.unmodifiableSortedMap((SortedMap<Object, ?>)(SortedMap)map);
        }
        return Collections.unmodifiableMap((Map<? extends K, ? extends V>)map);
    }
    
    static <E> Comparator<? super E> orNaturalOrder(final Comparator<? super E> comparator) {
        if (comparator != null) {
            return comparator;
        }
        return (Comparator<? super E>)Ordering.natural();
    }
    
    public static <K, V> Map<K, V> asMap(final Set<K> set, final Function<? super K, V> function) {
        return (Map<K, V>)new Maps.AsMapView((Set)set, (Function)function);
    }
    
    public static <K, V> SortedMap<K, V> asMap(final SortedSet<K> set, final Function<? super K, V> function) {
        return (SortedMap<K, V>)new Maps.SortedAsMapView((SortedSet)set, (Function)function);
    }
    
    @GwtIncompatible
    public static <K, V> NavigableMap<K, V> asMap(final NavigableSet<K> set, final Function<? super K, V> function) {
        return (NavigableMap<K, V>)new Maps.NavigableAsMapView((NavigableSet)set, (Function)function);
    }
    
    static <K, V> Iterator<Map.Entry<K, V>> asMapEntryIterator(final Set<K> set, final Function<? super K, V> function) {
        return new TransformedIterator<K, Map.Entry<K, V>>(set.iterator()) {
            @Override
            Map.Entry<K, V> transform(@ParametricNullness final K key) {
                return Maps.immutableEntry(key, function.apply(key));
            }
        };
    }
    
    private static <E> Set<E> removeOnlySet(final Set<E> set) {
        return (Set<E>)new Maps.Maps$4((Set)set);
    }
    
    private static <E> SortedSet<E> removeOnlySortedSet(final SortedSet<E> set) {
        return (SortedSet<E>)new Maps.Maps$5((SortedSet)set);
    }
    
    @GwtIncompatible
    private static <E> NavigableSet<E> removeOnlyNavigableSet(final NavigableSet<E> set) {
        return (NavigableSet<E>)new Maps.Maps$6((NavigableSet)set);
    }
    
    public static <K, V> ImmutableMap<K, V> toMap(final Iterable<K> keys, final Function<? super K, V> valueFunction) {
        return toMap(keys.iterator(), valueFunction);
    }
    
    public static <K, V> ImmutableMap<K, V> toMap(final Iterator<K> keys, final Function<? super K, V> valueFunction) {
        Preconditions.checkNotNull(valueFunction);
        final ImmutableMap.Builder<K, V> builder = ImmutableMap.builder();
        while (keys.hasNext()) {
            final K key = keys.next();
            builder.put(key, valueFunction.apply(key));
        }
        return builder.buildKeepingLast();
    }
    
    @CanIgnoreReturnValue
    public static <K, V> ImmutableMap<K, V> uniqueIndex(final Iterable<V> values, final Function<? super V, K> keyFunction) {
        if (values instanceof Collection) {
            return uniqueIndex(values.iterator(), keyFunction, ImmutableMap.builderWithExpectedSize(((Collection)values).size()));
        }
        return uniqueIndex(values.iterator(), keyFunction);
    }
    
    @CanIgnoreReturnValue
    public static <K, V> ImmutableMap<K, V> uniqueIndex(final Iterator<V> values, final Function<? super V, K> keyFunction) {
        return uniqueIndex(values, keyFunction, ImmutableMap.builder());
    }
    
    private static <K, V> ImmutableMap<K, V> uniqueIndex(final Iterator<V> values, final Function<? super V, K> keyFunction, final ImmutableMap.Builder<K, V> builder) {
        Preconditions.checkNotNull(keyFunction);
        while (values.hasNext()) {
            final V value = values.next();
            builder.put(keyFunction.apply(value), value);
        }
        try {
            return builder.buildOrThrow();
        }
        catch (final IllegalArgumentException duplicateKeys) {
            throw new IllegalArgumentException(duplicateKeys.getMessage() + ". To index multiple values under a key, use Multimaps.index.");
        }
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    public static ImmutableMap<String, String> fromProperties(final Properties properties) {
        final ImmutableMap.Builder<String, String> builder = ImmutableMap.builder();
        final Enumeration<?> e = properties.propertyNames();
        while (e.hasMoreElements()) {
            final String key = Objects.requireNonNull(e.nextElement());
            builder.put(key, Objects.requireNonNull(properties.getProperty(key)));
        }
        return builder.buildOrThrow();
    }
    
    public static <K, V> Map.Entry<K, V> immutableEntry(@ParametricNullness final K key, @ParametricNullness final V value) {
        return new AbstractMap.SimpleImmutableEntry<K, V>(key, value);
    }
    
    static <K, V> Set<Map.Entry<K, V>> unmodifiableEntrySet(final Set<Map.Entry<K, V>> entrySet) {
        return (Set<Map.Entry<K, V>>)new Maps.UnmodifiableEntrySet((Set)Collections.unmodifiableSet((Set<?>)entrySet));
    }
    
    static <K, V> Map.Entry<K, V> unmodifiableEntry(final Map.Entry<? extends K, ? extends V> entry) {
        Preconditions.checkNotNull(entry);
        return new AbstractMapEntry<K, V>() {
            @ParametricNullness
            @Override
            public K getKey() {
                return entry.getKey();
            }
            
            @ParametricNullness
            @Override
            public V getValue() {
                return entry.getValue();
            }
        };
    }
    
    static <K, V> UnmodifiableIterator<Map.Entry<K, V>> unmodifiableEntryIterator(final Iterator<Map.Entry<K, V>> entryIterator) {
        return new UnmodifiableIterator<Map.Entry<K, V>>() {
            @Override
            public boolean hasNext() {
                return entryIterator.hasNext();
            }
            
            @Override
            public Map.Entry<K, V> next() {
                return Maps.unmodifiableEntry((Map.Entry<? extends K, ? extends V>)entryIterator.next());
            }
        };
    }
    
    public static <A, B> Converter<A, B> asConverter(final BiMap<A, B> bimap) {
        return new BiMapConverter<A, B>(bimap);
    }
    
    @J2ktIncompatible
    public static <K, V> BiMap<K, V> synchronizedBiMap(final BiMap<K, V> bimap) {
        return Synchronized.biMap((BiMap)bimap, (Object)null);
    }
    
    public static <K, V> BiMap<K, V> unmodifiableBiMap(final BiMap<? extends K, ? extends V> bimap) {
        return (BiMap<K, V>)new Maps.UnmodifiableBiMap((BiMap)bimap, (BiMap)null);
    }
    
    public static <K, V1, V2> Map<K, V2> transformValues(final Map<K, V1> fromMap, final Function<? super V1, V2> function) {
        Preconditions.checkNotNull(function);
        return transformEntries(fromMap, (key, value) -> function.apply(value));
    }
    
    public static <K, V1, V2> SortedMap<K, V2> transformValues(final SortedMap<K, V1> fromMap, final Function<? super V1, V2> function) {
        Preconditions.checkNotNull(function);
        return transformEntries(fromMap, (key, value) -> function.apply(value));
    }
    
    @GwtIncompatible
    public static <K, V1, V2> NavigableMap<K, V2> transformValues(final NavigableMap<K, V1> fromMap, final Function<? super V1, V2> function) {
        Preconditions.checkNotNull(function);
        return transformEntries(fromMap, (key, value) -> function.apply(value));
    }
    
    public static <K, V1, V2> Map<K, V2> transformEntries(final Map<K, V1> fromMap, final EntryTransformer<? super K, ? super V1, V2> transformer) {
        return (Map<K, V2>)new TransformedEntriesMap((Map<Object, Object>)fromMap, (EntryTransformer<? super Object, ? super Object, Object>)transformer);
    }
    
    public static <K, V1, V2> SortedMap<K, V2> transformEntries(final SortedMap<K, V1> fromMap, final EntryTransformer<? super K, ? super V1, V2> transformer) {
        return (SortedMap<K, V2>)new Maps.TransformedEntriesSortedMap((SortedMap)fromMap, (EntryTransformer)transformer);
    }
    
    @GwtIncompatible
    public static <K, V1, V2> NavigableMap<K, V2> transformEntries(final NavigableMap<K, V1> fromMap, final EntryTransformer<? super K, ? super V1, V2> transformer) {
        return (NavigableMap<K, V2>)new Maps.TransformedEntriesNavigableMap((NavigableMap)fromMap, (EntryTransformer)transformer);
    }
    
    static <V2, K, V1> Map.Entry<K, V2> transformEntry(final EntryTransformer<? super K, ? super V1, V2> transformer, final Map.Entry<K, V1> entry) {
        Preconditions.checkNotNull(transformer);
        Preconditions.checkNotNull(entry);
        return new AbstractMapEntry<K, V2>() {
            @ParametricNullness
            @Override
            public K getKey() {
                return entry.getKey();
            }
            
            @ParametricNullness
            @Override
            public V2 getValue() {
                return transformer.transformEntry(entry.getKey(), entry.getValue());
            }
        };
    }
    
    static <K, V1, V2> Function<Map.Entry<K, V1>, Map.Entry<K, V2>> asEntryToEntryFunction(final EntryTransformer<? super K, ? super V1, V2> transformer) {
        Preconditions.checkNotNull(transformer);
        return (Function<Map.Entry<K, V1>, Map.Entry<K, V2>>)(entry -> transformEntry((EntryTransformer<? super Object, ? super Object, Object>)transformer, (Map.Entry<Object, Object>)entry));
    }
    
    static <K> Predicate<Map.Entry<K, ?>> keyPredicateOnEntries(final Predicate<? super K> keyPredicate) {
        return Predicates.compose(keyPredicate, (Function<Map.Entry<K, ?>, ? extends K>)keyFunction());
    }
    
    static <V> Predicate<Map.Entry<?, V>> valuePredicateOnEntries(final Predicate<? super V> valuePredicate) {
        return Predicates.compose(valuePredicate, (Function<Map.Entry<?, V>, ? extends V>)valueFunction());
    }
    
    public static <K, V> Map<K, V> filterKeys(final Map<K, V> unfiltered, final Predicate<? super K> keyPredicate) {
        Preconditions.checkNotNull(keyPredicate);
        final Predicate<Map.Entry<K, ?>> entryPredicate = keyPredicateOnEntries(keyPredicate);
        return (Map<K, V>)((unfiltered instanceof Maps.AbstractFilteredMap) ? filterFiltered((Maps.AbstractFilteredMap<K, V>)unfiltered, entryPredicate) : new Maps.FilteredKeyMap((Map)Preconditions.checkNotNull(unfiltered), (Predicate)keyPredicate, (Predicate)entryPredicate));
    }
    
    public static <K, V> SortedMap<K, V> filterKeys(final SortedMap<K, V> unfiltered, final Predicate<? super K> keyPredicate) {
        return (SortedMap<K, V>)filterEntries((SortedMap<Object, Object>)unfiltered, keyPredicateOnEntries((Predicate<? super Object>)keyPredicate));
    }
    
    @GwtIncompatible
    public static <K, V> NavigableMap<K, V> filterKeys(final NavigableMap<K, V> unfiltered, final Predicate<? super K> keyPredicate) {
        return (NavigableMap<K, V>)filterEntries((NavigableMap<Object, Object>)unfiltered, keyPredicateOnEntries((Predicate<? super Object>)keyPredicate));
    }
    
    public static <K, V> BiMap<K, V> filterKeys(final BiMap<K, V> unfiltered, final Predicate<? super K> keyPredicate) {
        Preconditions.checkNotNull(keyPredicate);
        return (BiMap<K, V>)filterEntries((BiMap<Object, Object>)unfiltered, keyPredicateOnEntries((Predicate<? super Object>)keyPredicate));
    }
    
    public static <K, V> Map<K, V> filterValues(final Map<K, V> unfiltered, final Predicate<? super V> valuePredicate) {
        return (Map<K, V>)filterEntries((Map<Object, Object>)unfiltered, valuePredicateOnEntries((Predicate<? super Object>)valuePredicate));
    }
    
    public static <K, V> SortedMap<K, V> filterValues(final SortedMap<K, V> unfiltered, final Predicate<? super V> valuePredicate) {
        return (SortedMap<K, V>)filterEntries((SortedMap<Object, Object>)unfiltered, valuePredicateOnEntries((Predicate<? super Object>)valuePredicate));
    }
    
    @GwtIncompatible
    public static <K, V> NavigableMap<K, V> filterValues(final NavigableMap<K, V> unfiltered, final Predicate<? super V> valuePredicate) {
        return (NavigableMap<K, V>)filterEntries((NavigableMap<Object, Object>)unfiltered, valuePredicateOnEntries((Predicate<? super Object>)valuePredicate));
    }
    
    public static <K, V> BiMap<K, V> filterValues(final BiMap<K, V> unfiltered, final Predicate<? super V> valuePredicate) {
        return (BiMap<K, V>)filterEntries((BiMap<Object, Object>)unfiltered, valuePredicateOnEntries((Predicate<? super Object>)valuePredicate));
    }
    
    public static <K, V> Map<K, V> filterEntries(final Map<K, V> unfiltered, final Predicate<? super Map.Entry<K, V>> entryPredicate) {
        Preconditions.checkNotNull(entryPredicate);
        return (Map<K, V>)((unfiltered instanceof Maps.AbstractFilteredMap) ? filterFiltered((Maps.AbstractFilteredMap<K, V>)unfiltered, entryPredicate) : new Maps.FilteredEntryMap((Map)Preconditions.checkNotNull(unfiltered), (Predicate)entryPredicate));
    }
    
    public static <K, V> SortedMap<K, V> filterEntries(final SortedMap<K, V> unfiltered, final Predicate<? super Map.Entry<K, V>> entryPredicate) {
        Preconditions.checkNotNull(entryPredicate);
        return (SortedMap<K, V>)((unfiltered instanceof Maps.FilteredEntrySortedMap) ? filterFiltered((Maps.FilteredEntrySortedMap<K, V>)unfiltered, entryPredicate) : new Maps.FilteredEntrySortedMap((SortedMap)Preconditions.checkNotNull(unfiltered), (Predicate)entryPredicate));
    }
    
    @GwtIncompatible
    public static <K, V> NavigableMap<K, V> filterEntries(final NavigableMap<K, V> unfiltered, final Predicate<? super Map.Entry<K, V>> entryPredicate) {
        Preconditions.checkNotNull(entryPredicate);
        return (NavigableMap<K, V>)((unfiltered instanceof Maps.FilteredEntryNavigableMap) ? filterFiltered((Maps.FilteredEntryNavigableMap<K, V>)unfiltered, entryPredicate) : new Maps.FilteredEntryNavigableMap((NavigableMap)Preconditions.checkNotNull(unfiltered), (Predicate)entryPredicate));
    }
    
    public static <K, V> BiMap<K, V> filterEntries(final BiMap<K, V> unfiltered, final Predicate<? super Map.Entry<K, V>> entryPredicate) {
        Preconditions.checkNotNull(unfiltered);
        Preconditions.checkNotNull(entryPredicate);
        return (BiMap<K, V>)((unfiltered instanceof Maps.FilteredEntryBiMap) ? filterFiltered((Maps.FilteredEntryBiMap<K, V>)unfiltered, entryPredicate) : new Maps.FilteredEntryBiMap((BiMap)unfiltered, (Predicate)entryPredicate));
    }
    
    private static <K, V> Map<K, V> filterFiltered(final Maps.AbstractFilteredMap<K, V> map, final Predicate<? super Map.Entry<K, V>> entryPredicate) {
        return (Map<K, V>)new Maps.FilteredEntryMap(map.unfiltered, (Predicate)Predicates.and(map.predicate, (Predicate<? super Object>)entryPredicate));
    }
    
    private static <K, V> SortedMap<K, V> filterFiltered(final Maps.FilteredEntrySortedMap<K, V> map, final Predicate<? super Map.Entry<K, V>> entryPredicate) {
        final Predicate<Map.Entry<K, V>> predicate = Predicates.and((Predicate<? super Map.Entry<K, V>>)map.predicate, entryPredicate);
        return (SortedMap<K, V>)new Maps.FilteredEntrySortedMap(map.sortedMap(), (Predicate)predicate);
    }
    
    @GwtIncompatible
    private static <K, V> NavigableMap<K, V> filterFiltered(final Maps.FilteredEntryNavigableMap<K, V> map, final Predicate<? super Map.Entry<K, V>> entryPredicate) {
        final Predicate<Map.Entry<K, V>> predicate = Predicates.and((Predicate<? super Map.Entry<K, V>>)Maps.FilteredEntryNavigableMap.access$500((Maps.FilteredEntryNavigableMap)map), entryPredicate);
        return (NavigableMap<K, V>)new Maps.FilteredEntryNavigableMap(Maps.FilteredEntryNavigableMap.access$600((Maps.FilteredEntryNavigableMap)map), (Predicate)predicate);
    }
    
    private static <K, V> BiMap<K, V> filterFiltered(final Maps.FilteredEntryBiMap<K, V> map, final Predicate<? super Map.Entry<K, V>> entryPredicate) {
        final Predicate<Map.Entry<K, V>> predicate = Predicates.and((Predicate<? super Map.Entry<K, V>>)map.predicate, entryPredicate);
        return (BiMap<K, V>)new Maps.FilteredEntryBiMap(map.unfiltered(), (Predicate)predicate);
    }
    
    @GwtIncompatible
    public static <K, V> NavigableMap<K, V> unmodifiableNavigableMap(final NavigableMap<K, ? extends V> map) {
        Preconditions.checkNotNull(map);
        if (map instanceof Maps.UnmodifiableNavigableMap) {
            final NavigableMap<K, V> result = (NavigableMap<K, V>)map;
            return result;
        }
        return (NavigableMap<K, V>)new Maps.UnmodifiableNavigableMap((NavigableMap)map);
    }
    
    private static <K, V> Map.Entry<K, V> unmodifiableOrNull(final Map.Entry<K, ? extends V> entry) {
        return (Map.Entry<K, V>)((entry == null) ? null : unmodifiableEntry((Map.Entry<?, ?>)entry));
    }
    
    @GwtIncompatible
    @J2ktIncompatible
    public static <K, V> NavigableMap<K, V> synchronizedNavigableMap(final NavigableMap<K, V> navigableMap) {
        return Synchronized.navigableMap((NavigableMap)navigableMap);
    }
    
    static <V> V safeGet(final Map<?, V> map, final Object key) {
        Preconditions.checkNotNull(map);
        try {
            return map.get(key);
        }
        catch (final ClassCastException | NullPointerException e) {
            return null;
        }
    }
    
    static boolean safeContainsKey(final Map<?, ?> map, final Object key) {
        Preconditions.checkNotNull(map);
        try {
            return map.containsKey(key);
        }
        catch (final ClassCastException | NullPointerException e) {
            return false;
        }
    }
    
    static <V> V safeRemove(final Map<?, V> map, final Object key) {
        Preconditions.checkNotNull(map);
        try {
            return map.remove(key);
        }
        catch (final ClassCastException | NullPointerException e) {
            return null;
        }
    }
    
    static boolean containsKeyImpl(final Map<?, ?> map, final Object key) {
        return Iterators.contains(keyIterator(map.entrySet().iterator()), key);
    }
    
    static boolean containsValueImpl(final Map<?, ?> map, final Object value) {
        return Iterators.contains(valueIterator(map.entrySet().iterator()), value);
    }
    
    static <K, V> boolean containsEntryImpl(final Collection<Map.Entry<K, V>> c, final Object o) {
        return o instanceof Map.Entry && c.contains(unmodifiableEntry((Map.Entry<?, ?>)o));
    }
    
    static <K, V> boolean removeEntryImpl(final Collection<Map.Entry<K, V>> c, final Object o) {
        return o instanceof Map.Entry && c.remove(unmodifiableEntry((Map.Entry<?, ?>)o));
    }
    
    static boolean equalsImpl(final Map<?, ?> map, final Object object) {
        if (map == object) {
            return true;
        }
        if (object instanceof Map) {
            final Map<?, ?> o = (Map<?, ?>)object;
            return map.entrySet().equals(o.entrySet());
        }
        return false;
    }
    
    static String toStringImpl(final Map<?, ?> map) {
        final StringBuilder sb = Collections2.newStringBuilderForCollection(map.size()).append('{');
        boolean first = true;
        for (final Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            first = false;
            sb.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return sb.append('}').toString();
    }
    
    static <K, V> void putAllImpl(final Map<K, V> self, final Map<? extends K, ? extends V> map) {
        for (final Map.Entry<? extends K, ? extends V> entry : map.entrySet()) {
            self.put((K)entry.getKey(), (V)entry.getValue());
        }
    }
    
    static <K> K keyOrNull(final Map.Entry<K, ?> entry) {
        return (entry == null) ? null : entry.getKey();
    }
    
    static <V> V valueOrNull(final Map.Entry<?, V> entry) {
        return (entry == null) ? null : entry.getValue();
    }
    
    static <E> ImmutableMap<E, Integer> indexMap(final Collection<E> list) {
        final ImmutableMap.Builder<E, Integer> builder = new ImmutableMap.Builder<E, Integer>(list.size());
        int i = 0;
        for (final E e : list) {
            builder.put(e, i++);
        }
        return builder.buildOrThrow();
    }
    
    @GwtIncompatible
    public static <K extends Comparable<? super K>, V> NavigableMap<K, V> subMap(final NavigableMap<K, V> map, final Range<K> range) {
        if (map.comparator() != null && map.comparator() != Ordering.natural() && range.hasLowerBound() && range.hasUpperBound()) {
            Preconditions.checkArgument(map.comparator().compare(range.lowerEndpoint(), range.upperEndpoint()) <= 0, (Object)"map is using a custom comparator which is inconsistent with the natural ordering.");
        }
        if (range.hasLowerBound() && range.hasUpperBound()) {
            return map.subMap(range.lowerEndpoint(), range.lowerBoundType() == BoundType.CLOSED, range.upperEndpoint(), range.upperBoundType() == BoundType.CLOSED);
        }
        if (range.hasLowerBound()) {
            return map.tailMap(range.lowerEndpoint(), range.lowerBoundType() == BoundType.CLOSED);
        }
        if (range.hasUpperBound()) {
            return map.headMap(range.upperEndpoint(), range.upperBoundType() == BoundType.CLOSED);
        }
        return Preconditions.checkNotNull(map);
    }
    
    private static final class BiMapConverter<A, B> extends Converter<A, B> implements Serializable
    {
        private final BiMap<A, B> bimap;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 0L;
        
        BiMapConverter(final BiMap<A, B> bimap) {
            this.bimap = Preconditions.checkNotNull(bimap);
        }
        
        @Override
        protected B doForward(final A a) {
            return convert(this.bimap, a);
        }
        
        @Override
        protected A doBackward(final B b) {
            return convert(this.bimap.inverse(), b);
        }
        
        private static <X, Y> Y convert(final BiMap<X, Y> bimap, final X input) {
            final Y output = bimap.get(input);
            Preconditions.checkArgument(output != null, "No non-null mapping present for input: %s", input);
            return output;
        }
        
        @Override
        public boolean equals(final Object object) {
            if (object instanceof BiMapConverter) {
                final BiMapConverter<?, ?> that = (BiMapConverter<?, ?>)object;
                return this.bimap.equals(that.bimap);
            }
            return false;
        }
        
        @Override
        public int hashCode() {
            return this.bimap.hashCode();
        }
        
        @Override
        public String toString() {
            return "Maps.asConverter(" + this.bimap + ")";
        }
    }
    
    private static class TransformedEntriesMap<K, V1, V2> extends IteratorBasedAbstractMap<K, V2>
    {
        final Map<K, V1> fromMap;
        final EntryTransformer<? super K, ? super V1, V2> transformer;
        
        TransformedEntriesMap(final Map<K, V1> fromMap, final EntryTransformer<? super K, ? super V1, V2> transformer) {
            this.fromMap = Preconditions.checkNotNull(fromMap);
            this.transformer = Preconditions.checkNotNull(transformer);
        }
        
        @Override
        public int size() {
            return this.fromMap.size();
        }
        
        @Override
        public boolean containsKey(final Object key) {
            return this.fromMap.containsKey(key);
        }
        
        @Override
        public V2 get(final Object key) {
            return this.getOrDefault(key, null);
        }
        
        @Override
        public V2 getOrDefault(final Object key, final V2 defaultValue) {
            final V1 value = this.fromMap.get(key);
            if (value != null || this.fromMap.containsKey(key)) {
                return this.transformer.transformEntry((Object)key, (Object)NullnessCasts.uncheckedCastNullableTToT(value));
            }
            return defaultValue;
        }
        
        @Override
        public V2 remove(final Object key) {
            return this.fromMap.containsKey(key) ? this.transformer.transformEntry((Object)key, (Object)NullnessCasts.uncheckedCastNullableTToT(this.fromMap.remove(key))) : null;
        }
        
        @Override
        public void clear() {
            this.fromMap.clear();
        }
        
        @Override
        public Set<K> keySet() {
            return this.fromMap.keySet();
        }
        
        @Override
        Iterator<Map.Entry<K, V2>> entryIterator() {
            return Iterators.transform(this.fromMap.entrySet().iterator(), (Function<? super Map.Entry<K, V1>, ? extends Map.Entry<K, V2>>)Maps.asEntryToEntryFunction((EntryTransformer<? super Object, ? super Object, V2>)this.transformer));
        }
        
        @Override
        Spliterator<Map.Entry<K, V2>> entrySpliterator() {
            return CollectSpliterators.map(this.fromMap.entrySet().spliterator(), (java.util.function.Function<? super Map.Entry<K, V1>, ? extends Map.Entry<K, V2>>)Maps.asEntryToEntryFunction((EntryTransformer<? super Object, ? super Object, V2>)this.transformer));
        }
        
        @Override
        public void forEach(final BiConsumer<? super K, ? super V2> action) {
            Preconditions.checkNotNull(action);
            this.fromMap.forEach((k, v1) -> action.accept(k, this.transformer.transformEntry((Object)k, (Object)v1)));
        }
        
        @Override
        public Collection<V2> values() {
            return (Collection<V2>)new Maps.Values((Map)this);
        }
    }
    
    abstract static class ViewCachingAbstractMap<K, V> extends AbstractMap<K, V>
    {
        @LazyInit
        private transient Set<Map.Entry<K, V>> entrySet;
        @LazyInit
        private transient Set<K> keySet;
        @LazyInit
        private transient Collection<V> values;
        
        abstract Set<Map.Entry<K, V>> createEntrySet();
        
        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            final Set<Map.Entry<K, V>> result = this.entrySet;
            return (result == null) ? (this.entrySet = this.createEntrySet()) : result;
        }
        
        @Override
        public Set<K> keySet() {
            final Set<K> result = this.keySet;
            return (result == null) ? (this.keySet = this.createKeySet()) : result;
        }
        
        Set<K> createKeySet() {
            return (Set<K>)new KeySet((Map<Object, Object>)this);
        }
        
        @Override
        public Collection<V> values() {
            final Collection<V> result = this.values;
            return (result == null) ? (this.values = this.createValues()) : result;
        }
        
        Collection<V> createValues() {
            return (Collection<V>)new Maps.Values((Map)this);
        }
    }
    
    abstract static class IteratorBasedAbstractMap<K, V> extends AbstractMap<K, V>
    {
        @Override
        public abstract int size();
        
        abstract Iterator<Map.Entry<K, V>> entryIterator();
        
        Spliterator<Map.Entry<K, V>> entrySpliterator() {
            return Spliterators.spliterator((Iterator<? extends Map.Entry<K, V>>)this.entryIterator(), (long)this.size(), 65);
        }
        
        @Override
        public Set<Map.Entry<K, V>> entrySet() {
            return (Set<Map.Entry<K, V>>)new EntrySet<K, V>() {
                @Override
                Map<K, V> map() {
                    return IteratorBasedAbstractMap.this;
                }
                
                @Override
                public Iterator<Map.Entry<K, V>> iterator() {
                    return IteratorBasedAbstractMap.this.entryIterator();
                }
                
                @Override
                public Spliterator<Map.Entry<K, V>> spliterator() {
                    return IteratorBasedAbstractMap.this.entrySpliterator();
                }
                
                @Override
                public void forEach(final Consumer<? super Map.Entry<K, V>> action) {
                    IteratorBasedAbstractMap.this.forEachEntry(action);
                }
            };
        }
        
        void forEachEntry(final Consumer<? super Map.Entry<K, V>> action) {
            this.entryIterator().forEachRemaining(action);
        }
        
        @Override
        public void clear() {
            Iterators.clear(this.entryIterator());
        }
    }
    
    static class KeySet<K, V> extends Sets.ImprovedAbstractSet<K>
    {
        @Weak
        final Map<K, V> map;
        
        KeySet(final Map<K, V> map) {
            this.map = Preconditions.checkNotNull(map);
        }
        
        Map<K, V> map() {
            return this.map;
        }
        
        @Override
        public Iterator<K> iterator() {
            return Maps.keyIterator(this.map().entrySet().iterator());
        }
        
        @Override
        public void forEach(final Consumer<? super K> action) {
            Preconditions.checkNotNull(action);
            this.map.forEach((k, v) -> action.accept(k));
        }
        
        @Override
        public int size() {
            return this.map().size();
        }
        
        @Override
        public boolean isEmpty() {
            return this.map().isEmpty();
        }
        
        @Override
        public boolean contains(final Object o) {
            return this.map().containsKey(o);
        }
        
        @Override
        public boolean remove(final Object o) {
            if (this.contains(o)) {
                this.map().remove(o);
                return true;
            }
            return false;
        }
        
        @Override
        public void clear() {
            this.map().clear();
        }
    }
    
    abstract static class EntrySet<K, V> extends Sets.ImprovedAbstractSet<Map.Entry<K, V>>
    {
        abstract Map<K, V> map();
        
        @Override
        public int size() {
            return this.map().size();
        }
        
        @Override
        public void clear() {
            this.map().clear();
        }
        
        @Override
        public boolean contains(final Object o) {
            if (o instanceof Map.Entry) {
                final Map.Entry<?, ?> entry = (Map.Entry<?, ?>)o;
                final Object key = entry.getKey();
                final V value = Maps.safeGet(this.map(), key);
                return Objects.equals(value, entry.getValue()) && (value != null || this.map().containsKey(key));
            }
            return false;
        }
        
        @Override
        public boolean isEmpty() {
            return this.map().isEmpty();
        }
        
        @Override
        public boolean remove(final Object o) {
            if (this.contains(o) && o instanceof Map.Entry) {
                final Map.Entry<?, ?> entry = (Map.Entry<?, ?>)o;
                return this.map().keySet().remove(entry.getKey());
            }
            return false;
        }
        
        @Override
        public boolean removeAll(final Collection<?> c) {
            try {
                return super.removeAll(Preconditions.checkNotNull(c));
            }
            catch (final UnsupportedOperationException e) {
                return Sets.removeAllImpl(this, c.iterator());
            }
        }
        
        @Override
        public boolean retainAll(final Collection<?> c) {
            try {
                return super.retainAll(Preconditions.checkNotNull(c));
            }
            catch (final UnsupportedOperationException e) {
                final Set<Object> keys = Sets.newHashSetWithExpectedSize(c.size());
                for (final Object o : c) {
                    if (this.contains(o) && o instanceof Map.Entry) {
                        final Map.Entry<?, ?> entry = (Map.Entry<?, ?>)o;
                        keys.add(entry.getKey());
                    }
                }
                return this.map().keySet().retainAll(keys);
            }
        }
    }
    
    @FunctionalInterface
    public interface EntryTransformer<K, V1, V2>
    {
        @ParametricNullness
        V2 transformEntry(@ParametricNullness final K key, @ParametricNullness final V1 value);
    }
}
