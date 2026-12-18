// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.List;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.GwtCompatible;
import java.io.Serializable;

@GwtCompatible
final class AllEqualOrdering extends Ordering<Object> implements Serializable
{
    static final AllEqualOrdering INSTANCE;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    @Override
    public int compare(final Object left, final Object right) {
        return 0;
    }
    
    @Override
    public <E> List<E> sortedCopy(final Iterable<E> iterable) {
        return (List<E>)Lists.newArrayList((Iterable<?>)iterable);
    }
    
    @Override
    public <E> ImmutableList<E> immutableSortedCopy(final Iterable<E> iterable) {
        return ImmutableList.copyOf((Iterable<? extends E>)iterable);
    }
    
    @Override
    public <S> Ordering<S> reverse() {
        return (Ordering<S>)this;
    }
    
    private Object readResolve() {
        return AllEqualOrdering.INSTANCE;
    }
    
    @Override
    public String toString() {
        return "Ordering.allEqual()";
    }
    
    static {
        INSTANCE = new AllEqualOrdering();
    }
}
