// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.ints;

import java.lang.invoke.SerializedLambda;
import java.util.Objects;
import java.io.Serializable;
import java.util.Comparator;

@FunctionalInterface
public interface IntComparator extends Comparator<Integer>
{
    int compare(final int p0, final int p1);
    
    default IntComparator reversed() {
        return IntComparators.oppositeComparator(this);
    }
    
    @Deprecated
    default int compare(final Integer ok1, final Integer ok2) {
        return this.compare((int)ok1, (int)ok2);
    }
    
    default IntComparator thenComparing(final IntComparator second) {
        return (k1, k2) -> {
            final int comp = this.compare(k1, k2);
            return (comp == 0) ? second.compare(k1, k2) : comp;
        };
    }
    
    default Comparator<Integer> thenComparing(final Comparator<? super Integer> second) {
        if (second instanceof IntComparator) {
            return this.thenComparing((IntComparator)second);
        }
        return super.thenComparing(second);
    }
    
    default <U extends Comparable<? super U>> IntComparator comparing(final Int2ObjectFunction<? extends U> keyExtractor) {
        Objects.requireNonNull(keyExtractor);
        return (k1, k2) -> keyExtractor.get(k1).compareTo(keyExtractor.get(k2));
    }
    
    default <U extends Comparable<? super U>> IntComparator comparing(final Int2ObjectFunction<? extends U> keyExtractor, final Comparator<? super U> keyComparator) {
        Objects.requireNonNull(keyExtractor);
        Objects.requireNonNull(keyComparator);
        return (k1, k2) -> keyComparator.compare(keyExtractor.get(k1), keyExtractor.get(k2));
    }
    
    default IntComparator comparingInt(final Int2IntFunction keyExtractor) {
        Objects.requireNonNull(keyExtractor);
        return (k1, k2) -> Integer.compare(keyExtractor.get(k1), keyExtractor.get(k2));
    }
    
    default IntComparator comparingLong(final Int2LongFunction keyExtractor) {
        Objects.requireNonNull(keyExtractor);
        return (k1, k2) -> Long.compare(keyExtractor.get(k1), keyExtractor.get(k2));
    }
    
    default IntComparator comparingDouble(final Int2DoubleFunction keyExtractor) {
        Objects.requireNonNull(keyExtractor);
        return (k1, k2) -> Double.compare(keyExtractor.get(k1), keyExtractor.get(k2));
    }
}
