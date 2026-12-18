// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import com.google.common.annotations.J2ktIncompatible;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;
import java.util.Map;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
final class Platform
{
    static <K, V> Map<K, V> newHashMapWithExpectedSize(final int expectedSize) {
        return (Map<K, V>)Maps.newHashMapWithExpectedSize(expectedSize);
    }
    
    static <K, V> Map<K, V> newLinkedHashMapWithExpectedSize(final int expectedSize) {
        return (Map<K, V>)Maps.newLinkedHashMapWithExpectedSize(expectedSize);
    }
    
    static <E> Set<E> newHashSetWithExpectedSize(final int expectedSize) {
        return (Set<E>)Sets.newHashSetWithExpectedSize(expectedSize);
    }
    
    static <E> Set<E> newConcurrentHashSet() {
        return (Set<E>)ConcurrentHashMap.newKeySet();
    }
    
    static <E> Set<E> newLinkedHashSetWithExpectedSize(final int expectedSize) {
        return (Set<E>)Sets.newLinkedHashSetWithExpectedSize(expectedSize);
    }
    
    static <K, V> Map<K, V> preservesInsertionOrderOnPutsMap() {
        return new LinkedHashMap<K, V>();
    }
    
    static <K, V> Map<K, V> preservesInsertionOrderOnPutsMapWithExpectedSize(final int expectedSize) {
        return (Map<K, V>)Maps.newLinkedHashMapWithExpectedSize(expectedSize);
    }
    
    static <E> Set<E> preservesInsertionOrderOnAddsSet() {
        return (Set<E>)CompactHashSet.create();
    }
    
    static <T> T[] newArray(final T[] reference, final int length) {
        final T[] empty = (reference.length == 0) ? reference : Arrays.copyOf(reference, 0);
        return Arrays.copyOf(empty, length);
    }
    
    static <T> T[] copy(final Object[] source, final int from, final int to, final T[] arrayOfType) {
        return Arrays.copyOfRange(source, from, to, (Class<? extends T[]>)arrayOfType.getClass());
    }
    
    @J2ktIncompatible
    static MapMaker tryWeakKeys(final MapMaker mapMaker) {
        return mapMaker.weakKeys();
    }
    
    static <E extends Enum<E>> Class<E> getDeclaringClassOrObjectForJ2cl(final E e) {
        return e.getDeclaringClass();
    }
    
    static int reduceIterationsIfGwt(final int iterations) {
        return iterations;
    }
    
    static int reduceExponentIfGwt(final int exponent) {
        return exponent;
    }
    
    private Platform() {
    }
}
