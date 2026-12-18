// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.floats;

import java.util.Iterator;
import java.util.Spliterator;
import java.util.Collection;
import it.unimi.dsi.fastutil.Size64;
import java.util.Set;

public interface FloatSet extends FloatCollection, Set<Float>
{
    FloatIterator iterator();
    
    default FloatSpliterator spliterator() {
        return FloatSpliterators.asSpliterator(this.iterator(), Size64.sizeOf(this), 321);
    }
    
    boolean remove(final float p0);
    
    @Deprecated
    default boolean remove(final Object o) {
        return super.remove(o);
    }
    
    @Deprecated
    default boolean add(final Float o) {
        return super.add(o);
    }
    
    @Deprecated
    default boolean contains(final Object o) {
        return super.contains(o);
    }
    
    @Deprecated
    default boolean rem(final float k) {
        return this.remove(k);
    }
    
    default FloatSet of() {
        return FloatSets.UNMODIFIABLE_EMPTY_SET;
    }
    
    default FloatSet of(final float e) {
        return FloatSets.singleton(e);
    }
    
    default FloatSet of(final float e0, final float e1) {
        final FloatArraySet innerSet = new FloatArraySet(2);
        innerSet.add(e0);
        if (!innerSet.add(e1)) {
            throw new IllegalArgumentException("Duplicate element: " + e1);
        }
        return FloatSets.unmodifiable((FloatSet)innerSet);
    }
    
    default FloatSet of(final float e0, final float e1, final float e2) {
        final FloatArraySet innerSet = new FloatArraySet(3);
        innerSet.add(e0);
        if (!innerSet.add(e1)) {
            throw new IllegalArgumentException("Duplicate element: " + e1);
        }
        if (!innerSet.add(e2)) {
            throw new IllegalArgumentException("Duplicate element: " + e2);
        }
        return FloatSets.unmodifiable((FloatSet)innerSet);
    }
    
    default FloatSet of(final float... a) {
        switch (a.length) {
            case 0: {
                return of();
            }
            case 1: {
                return of(a[0]);
            }
            case 2: {
                return of(a[0], a[1]);
            }
            case 3: {
                return of(a[0], a[1], a[2]);
            }
            default: {
                final FloatSet innerSet = (FloatSet)((a.length <= 4) ? new FloatArraySet(a.length) : new FloatOpenHashSet(a.length));
                for (final float element : a) {
                    if (!innerSet.add(element)) {
                        throw new IllegalArgumentException("Duplicate element: " + element);
                    }
                }
                return FloatSets.unmodifiable(innerSet);
            }
        }
    }
}
