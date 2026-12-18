// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import com.google.common.base.Preconditions;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.errorprone.annotations.concurrent.LazyInit;
import com.google.common.annotations.GwtCompatible;
import java.io.Serializable;

@GwtCompatible
final class NaturalOrdering extends Ordering<Comparable<?>> implements Serializable
{
    static final NaturalOrdering INSTANCE;
    @LazyInit
    private transient Ordering<Comparable<?>> nullsFirst;
    @LazyInit
    private transient Ordering<Comparable<?>> nullsLast;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    
    @Override
    public int compare(final Comparable<?> left, final Comparable<?> right) {
        Preconditions.checkNotNull(left);
        Preconditions.checkNotNull(right);
        return left.compareTo(right);
    }
    
    @Override
    public <S extends Comparable<?>> Ordering<S> nullsFirst() {
        Ordering<Comparable<?>> result = this.nullsFirst;
        if (result == null) {
            final Ordering<Object> nullsFirst = super.nullsFirst();
            this.nullsFirst = (Ordering<Comparable<?>>)nullsFirst;
            result = (Ordering<Comparable<?>>)nullsFirst;
        }
        return (Ordering<S>)result;
    }
    
    @Override
    public <S extends Comparable<?>> Ordering<S> nullsLast() {
        Ordering<Comparable<?>> result = this.nullsLast;
        if (result == null) {
            final Ordering<Object> nullsLast = super.nullsLast();
            this.nullsLast = (Ordering<Comparable<?>>)nullsLast;
            result = (Ordering<Comparable<?>>)nullsLast;
        }
        return (Ordering<S>)result;
    }
    
    @Override
    public <S extends Comparable<?>> Ordering<S> reverse() {
        return (Ordering<S>)ReverseNaturalOrdering.INSTANCE;
    }
    
    private Object readResolve() {
        return NaturalOrdering.INSTANCE;
    }
    
    @Override
    public String toString() {
        return "Ordering.natural()";
    }
    
    private NaturalOrdering() {
    }
    
    static {
        INSTANCE = new NaturalOrdering();
    }
}
