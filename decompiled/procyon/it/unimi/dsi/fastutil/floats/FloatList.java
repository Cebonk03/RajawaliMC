// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.floats;

import it.unimi.dsi.fastutil.SafeMath;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Spliterator;
import java.util.Comparator;
import java.util.Objects;
import java.util.function.UnaryOperator;
import java.util.function.DoubleUnaryOperator;
import java.util.Collection;
import it.unimi.dsi.fastutil.Size64;
import java.util.RandomAccess;
import java.util.List;

public interface FloatList extends List<Float>, Comparable<List<? extends Float>>, FloatCollection
{
    FloatListIterator iterator();
    
    default FloatSpliterator spliterator() {
        if (this instanceof RandomAccess) {
            return (FloatSpliterator)new AbstractFloatList.IndexBasedSpliterator(this, 0);
        }
        return FloatSpliterators.asSpliterator((FloatIterator)this.iterator(), Size64.sizeOf(this), 16720);
    }
    
    FloatListIterator listIterator();
    
    FloatListIterator listIterator(final int p0);
    
    FloatList subList(final int p0, final int p1);
    
    void size(final int p0);
    
    void getElements(final int p0, final float[] p1, final int p2, final int p3);
    
    void removeElements(final int p0, final int p1);
    
    void addElements(final int p0, final float[] p1);
    
    void addElements(final int p0, final float[] p1, final int p2, final int p3);
    
    default void setElements(final float[] a) {
        this.setElements(0, a);
    }
    
    default void setElements(final int index, final float[] a) {
        this.setElements(index, a, 0, a.length);
    }
    
    default void setElements(final int index, final float[] a, final int offset, final int length) {
        if (index < 0) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is negative");
        }
        if (index > this.size()) {
            throw new IndexOutOfBoundsException("Index (" + index + ") is greater than list size (" + this.size() + ")");
        }
        FloatArrays.ensureOffsetLength(a, offset, length);
        if (index + length > this.size()) {
            throw new IndexOutOfBoundsException("End index (" + (index + length) + ") is greater than list size (" + this.size() + ")");
        }
        final FloatListIterator iter = this.listIterator(index);
        int i = 0;
        while (i < length) {
            iter.nextFloat();
            iter.set(a[offset + i++]);
        }
    }
    
    boolean add(final float p0);
    
    void add(final int p0, final float p1);
    
    @Deprecated
    default void add(final int index, final Float key) {
        this.add(index, (float)key);
    }
    
    boolean addAll(final int p0, final FloatCollection p1);
    
    float set(final int p0, final float p1);
    
    default void replaceAll(final FloatUnaryOperator operator) {
        final FloatListIterator iter = this.listIterator();
        while (iter.hasNext()) {
            iter.set(operator.apply(iter.nextFloat()));
        }
    }
    
    default void replaceAll(final DoubleUnaryOperator operator) {
        this.replaceAll((operator instanceof FloatUnaryOperator) ? ((FloatUnaryOperator)operator) : (x -> SafeMath.safeDoubleToFloat(operator.applyAsDouble(x))));
    }
    
    @Deprecated
    default void replaceAll(final UnaryOperator<Float> operator) {
        Objects.requireNonNull(operator);
        FloatUnaryOperator operator2;
        if (operator instanceof FloatUnaryOperator) {
            operator2 = (FloatUnaryOperator)operator;
        }
        else {
            Objects.requireNonNull(operator);
            operator2 = operator::apply;
        }
        this.replaceAll(operator2);
    }
    
    float getFloat(final int p0);
    
    int indexOf(final float p0);
    
    int lastIndexOf(final float p0);
    
    @Deprecated
    default boolean contains(final Object key) {
        return super.contains(key);
    }
    
    @Deprecated
    default Float get(final int index) {
        return this.getFloat(index);
    }
    
    @Deprecated
    default int indexOf(final Object o) {
        return this.indexOf((float)o);
    }
    
    @Deprecated
    default int lastIndexOf(final Object o) {
        return this.lastIndexOf((float)o);
    }
    
    @Deprecated
    default boolean add(final Float k) {
        return this.add((float)k);
    }
    
    float removeFloat(final int p0);
    
    @Deprecated
    default boolean remove(final Object key) {
        return super.remove(key);
    }
    
    @Deprecated
    default Float remove(final int index) {
        return this.removeFloat(index);
    }
    
    @Deprecated
    default Float set(final int index, final Float k) {
        return this.set(index, (float)k);
    }
    
    default boolean addAll(final int index, final FloatList l) {
        return this.addAll(index, (FloatCollection)l);
    }
    
    default boolean addAll(final FloatList l) {
        return this.addAll(this.size(), l);
    }
    
    default FloatList of() {
        return (FloatList)FloatImmutableList.of();
    }
    
    default FloatList of(final float e) {
        return FloatLists.singleton(e);
    }
    
    default FloatList of(final float e0, final float e1) {
        return (FloatList)FloatImmutableList.of(new float[] { e0, e1 });
    }
    
    default FloatList of(final float e0, final float e1, final float e2) {
        return (FloatList)FloatImmutableList.of(new float[] { e0, e1, e2 });
    }
    
    default FloatList of(final float... a) {
        switch (a.length) {
            case 0: {
                return of();
            }
            case 1: {
                return of(a[0]);
            }
            default: {
                return (FloatList)FloatImmutableList.of(a);
            }
        }
    }
    
    @Deprecated
    default void sort(final Comparator<? super Float> comparator) {
        this.sort(FloatComparators.asFloatComparator((Comparator)comparator));
    }
    
    default void sort(final FloatComparator comparator) {
        final float[] elements = this.toFloatArray();
        if (comparator == null) {
            FloatArrays.stableSort(elements);
        }
        else {
            FloatArrays.stableSort(elements, comparator);
        }
        this.setElements(elements);
    }
    
    @Deprecated
    default void unstableSort(final Comparator<? super Float> comparator) {
        this.unstableSort(FloatComparators.asFloatComparator((Comparator)comparator));
    }
    
    default void unstableSort(final FloatComparator comparator) {
        final float[] elements = this.toFloatArray();
        if (comparator == null) {
            FloatArrays.unstableSort(elements);
        }
        else {
            FloatArrays.unstableSort(elements, comparator);
        }
        this.setElements(elements);
    }
}
