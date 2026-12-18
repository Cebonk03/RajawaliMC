// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import java.io.Serializable;
import com.google.errorprone.annotations.ForOverride;
import com.google.errorprone.annotations.InlineMe;
import com.google.common.annotations.GwtCompatible;
import java.util.function.BiPredicate;

@GwtCompatible
public abstract class Equivalence<T> implements BiPredicate<T, T>
{
    protected Equivalence() {
    }
    
    public final boolean equivalent(final T a, final T b) {
        return a == b || (a != null && b != null && this.doEquivalent(a, b));
    }
    
    @Deprecated
    @InlineMe(replacement = "this.equivalent(t, u)")
    @Override
    public final boolean test(final T t, final T u) {
        return this.equivalent(t, u);
    }
    
    @ForOverride
    protected abstract boolean doEquivalent(final T a, final T b);
    
    @Override
    public boolean equals(final Object object) {
        return super.equals(object);
    }
    
    public final int hash(final T t) {
        if (t == null) {
            return 0;
        }
        return this.doHash(t);
    }
    
    @ForOverride
    protected abstract int doHash(final T t);
    
    public final <F> Equivalence<F> onResultOf(final Function<? super F, ? extends T> function) {
        return (Equivalence<F>)new FunctionalEquivalence((Function<? super Object, ?>)function, (Equivalence<Object>)this);
    }
    
    public final <S extends T> Equivalence.Wrapper<S> wrap(@ParametricNullness final S reference) {
        return (Equivalence.Wrapper<S>)new Equivalence.Wrapper(this, (Object)reference, (Equivalence.Equivalence$1)null);
    }
    
    public final <S extends T> Equivalence<Iterable<S>> pairwise() {
        return (Equivalence<Iterable<S>>)new PairwiseEquivalence((Equivalence<Object>)this);
    }
    
    public final Predicate<T> equivalentTo(final T target) {
        return (Predicate<T>)new Equivalence.EquivalentToPredicate(this, (Object)target);
    }
    
    public static Equivalence<Object> equals() {
        return Equals.INSTANCE;
    }
    
    public static Equivalence<Object> identity() {
        return Identity.INSTANCE;
    }
    
    static final class Equals extends Equivalence<Object> implements Serializable
    {
        static final Equals INSTANCE;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 1L;
        
        @Override
        protected boolean doEquivalent(final Object a, final Object b) {
            return a.equals(b);
        }
        
        @Override
        protected int doHash(final Object o) {
            return o.hashCode();
        }
        
        private Object readResolve() {
            return Equals.INSTANCE;
        }
        
        static {
            INSTANCE = new Equals();
        }
    }
    
    static final class Identity extends Equivalence<Object> implements Serializable
    {
        static final Identity INSTANCE;
        @GwtIncompatible
        @J2ktIncompatible
        private static final long serialVersionUID = 1L;
        
        @Override
        protected boolean doEquivalent(final Object a, final Object b) {
            return false;
        }
        
        @Override
        protected int doHash(final Object o) {
            return System.identityHashCode(o);
        }
        
        private Object readResolve() {
            return Identity.INSTANCE;
        }
        
        static {
            INSTANCE = new Identity();
        }
    }
}
