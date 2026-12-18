// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.GwtCompatible;
import java.io.Serializable;

@GwtCompatible
final class FunctionalEquivalence<F, T> extends Equivalence<F> implements Serializable
{
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 0L;
    private final Function<? super F, ? extends T> function;
    private final Equivalence<T> resultEquivalence;
    
    FunctionalEquivalence(final Function<? super F, ? extends T> function, final Equivalence<T> resultEquivalence) {
        this.function = Preconditions.checkNotNull(function);
        this.resultEquivalence = Preconditions.checkNotNull(resultEquivalence);
    }
    
    @Override
    protected boolean doEquivalent(final F a, final F b) {
        return this.resultEquivalence.equivalent((T)this.function.apply(a), (T)this.function.apply(b));
    }
    
    @Override
    protected int doHash(final F a) {
        return this.resultEquivalence.hash((T)this.function.apply(a));
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj == this) {
            return true;
        }
        if (obj instanceof FunctionalEquivalence) {
            final FunctionalEquivalence<?, ?> that = (FunctionalEquivalence<?, ?>)obj;
            return this.function.equals(that.function) && this.resultEquivalence.equals(that.resultEquivalence);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return Objects.hashCode(this.function, this.resultEquivalence);
    }
    
    @Override
    public String toString() {
        return this.resultEquivalence + ".onResultOf(" + this.function + ")";
    }
}
