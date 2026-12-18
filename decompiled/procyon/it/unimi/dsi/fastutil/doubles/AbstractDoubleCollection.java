// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.doubles;

import java.util.Iterator;
import java.util.Collection;
import java.util.Arrays;
import java.util.AbstractCollection;

public abstract class AbstractDoubleCollection extends AbstractCollection<Double> implements DoubleCollection
{
    protected AbstractDoubleCollection() {
    }
    
    @Override
    public abstract DoubleIterator iterator();
    
    @Override
    public boolean add(final double k) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public boolean contains(final double k) {
        final DoubleIterator iterator = this.iterator();
        while (iterator.hasNext()) {
            if (k == iterator.nextDouble()) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean rem(final double k) {
        final DoubleIterator iterator = this.iterator();
        while (iterator.hasNext()) {
            if (k == iterator.nextDouble()) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }
    
    @Deprecated
    @Override
    public boolean add(final Double key) {
        return super.add(key);
    }
    
    @Deprecated
    @Override
    public boolean contains(final Object key) {
        return super.contains(key);
    }
    
    @Deprecated
    @Override
    public boolean remove(final Object key) {
        return super.remove(key);
    }
    
    @Override
    public double[] toArray(double[] a) {
        final int size = this.size();
        if (a == null) {
            a = new double[size];
        }
        else if (a.length < size) {
            a = Arrays.copyOf(a, size);
        }
        DoubleIterators.unwrap(this.iterator(), a);
        return a;
    }
    
    @Override
    public double[] toDoubleArray() {
        final int size = this.size();
        if (size == 0) {
            return DoubleArrays.EMPTY_ARRAY;
        }
        final double[] a = new double[size];
        DoubleIterators.unwrap(this.iterator(), a);
        return a;
    }
    
    @Deprecated
    @Override
    public double[] toDoubleArray(final double[] a) {
        return this.toArray(a);
    }
    
    @Override
    public final void forEach(final DoubleConsumer action) {
        super.forEach(action);
    }
    
    @Override
    public final boolean removeIf(final DoublePredicate filter) {
        return super.removeIf(filter);
    }
    
    @Override
    public boolean addAll(final DoubleCollection c) {
        boolean retVal = false;
        final DoubleIterator i = c.iterator();
        while (i.hasNext()) {
            if (this.add(i.nextDouble())) {
                retVal = true;
            }
        }
        return retVal;
    }
    
    @Override
    public boolean addAll(final Collection<? extends Double> c) {
        if (c instanceof DoubleCollection) {
            return this.addAll((DoubleCollection)c);
        }
        return super.addAll(c);
    }
    
    @Override
    public boolean containsAll(final DoubleCollection c) {
        final DoubleIterator i = c.iterator();
        while (i.hasNext()) {
            if (!this.contains(i.nextDouble())) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public boolean containsAll(final Collection<?> c) {
        if (c instanceof DoubleCollection) {
            return this.containsAll((DoubleCollection)c);
        }
        return super.containsAll(c);
    }
    
    @Override
    public boolean removeAll(final DoubleCollection c) {
        boolean retVal = false;
        final DoubleIterator i = c.iterator();
        while (i.hasNext()) {
            if (this.rem(i.nextDouble())) {
                retVal = true;
            }
        }
        return retVal;
    }
    
    @Override
    public boolean removeAll(final Collection<?> c) {
        if (c instanceof DoubleCollection) {
            return this.removeAll((DoubleCollection)c);
        }
        return super.removeAll(c);
    }
    
    @Override
    public boolean retainAll(final DoubleCollection c) {
        boolean retVal = false;
        final DoubleIterator i = this.iterator();
        while (i.hasNext()) {
            if (!c.contains(i.nextDouble())) {
                i.remove();
                retVal = true;
            }
        }
        return retVal;
    }
    
    @Override
    public boolean retainAll(final Collection<?> c) {
        if (c instanceof DoubleCollection) {
            return this.retainAll((DoubleCollection)c);
        }
        return super.retainAll(c);
    }
    
    @Override
    public String toString() {
        final StringBuilder s = new StringBuilder();
        final DoubleIterator i = this.iterator();
        int n = this.size();
        boolean first = true;
        s.append("{");
        while (n-- != 0) {
            if (first) {
                first = false;
            }
            else {
                s.append(", ");
            }
            final double k = i.nextDouble();
            s.append(String.valueOf(k));
        }
        s.append("}");
        return s.toString();
    }
}
