// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Iterator;
import com.google.common.base.Preconditions;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.GwtCompatible;
import java.io.Serializable;

@GwtCompatible
final class ReverseOrdering<T> extends Ordering<T> implements Serializable
{
    final Ordering<? super T> forwardOrder;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    ReverseOrdering(final Ordering<? super T> forwardOrder) {
        this.forwardOrder = Preconditions.checkNotNull(forwardOrder);
    }
    
    @Override
    public int compare(@ParametricNullness final T a, @ParametricNullness final T b) {
        return this.forwardOrder.compare((Object)b, (Object)a);
    }
    
    @Override
    public <S extends T> Ordering<S> reverse() {
        return (Ordering<S>)this.forwardOrder;
    }
    
    @Override
    public <E extends T> E min(@ParametricNullness final E a, @ParametricNullness final E b) {
        return this.forwardOrder.max(a, b);
    }
    
    @Override
    public <E extends T> E min(@ParametricNullness final E a, @ParametricNullness final E b, @ParametricNullness final E c, final E... rest) {
        return this.forwardOrder.max(a, b, c, rest);
    }
    
    @Override
    public <E extends T> E min(final Iterator<E> iterator) {
        return this.forwardOrder.max(iterator);
    }
    
    @Override
    public <E extends T> E min(final Iterable<E> iterable) {
        return this.forwardOrder.max(iterable);
    }
    
    @Override
    public <E extends T> E max(@ParametricNullness final E a, @ParametricNullness final E b) {
        return this.forwardOrder.min(a, b);
    }
    
    @Override
    public <E extends T> E max(@ParametricNullness final E a, @ParametricNullness final E b, @ParametricNullness final E c, final E... rest) {
        return this.forwardOrder.min(a, b, c, rest);
    }
    
    @Override
    public <E extends T> E max(final Iterator<E> iterator) {
        return this.forwardOrder.min(iterator);
    }
    
    @Override
    public <E extends T> E max(final Iterable<E> iterable) {
        return this.forwardOrder.min(iterable);
    }
    
    @Override
    public int hashCode() {
        return -this.forwardOrder.hashCode();
    }
    
    @Override
    public boolean equals(final Object object) {
        if (object == this) {
            return true;
        }
        if (object instanceof ReverseOrdering) {
            final ReverseOrdering<?> that = (ReverseOrdering<?>)object;
            return this.forwardOrder.equals(that.forwardOrder);
        }
        return false;
    }
    
    @Override
    public String toString() {
        return this.forwardOrder + ".reverse()";
    }
}
