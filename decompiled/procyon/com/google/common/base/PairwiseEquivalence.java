// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.base;

import java.util.Iterator;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.GwtCompatible;
import java.io.Serializable;

@GwtCompatible
final class PairwiseEquivalence<E, T extends E> extends Equivalence<Iterable<T>> implements Serializable
{
    final Equivalence<E> elementEquivalence;
    @GwtIncompatible
    @J2ktIncompatible
    private static final long serialVersionUID = 1L;
    
    PairwiseEquivalence(final Equivalence<E> elementEquivalence) {
        this.elementEquivalence = Preconditions.checkNotNull(elementEquivalence);
    }
    
    @Override
    protected boolean doEquivalent(final Iterable<T> iterableA, final Iterable<T> iterableB) {
        final Iterator<T> iteratorA = iterableA.iterator();
        final Iterator<T> iteratorB = iterableB.iterator();
        while (iteratorA.hasNext() && iteratorB.hasNext()) {
            if (!this.elementEquivalence.equivalent(iteratorA.next(), iteratorB.next())) {
                return false;
            }
        }
        return !iteratorA.hasNext() && !iteratorB.hasNext();
    }
    
    @Override
    protected int doHash(final Iterable<T> iterable) {
        int hash = 78721;
        for (final T element : iterable) {
            hash = hash * 24943 + this.elementEquivalence.hash(element);
        }
        return hash;
    }
    
    @Override
    public boolean equals(final Object obj) {
        if (obj instanceof PairwiseEquivalence) {
            final PairwiseEquivalence<Object, Object> that = (PairwiseEquivalence<Object, Object>)obj;
            return this.elementEquivalence.equals(that.elementEquivalence);
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.elementEquivalence.hashCode() ^ 0x46A3EB07;
    }
    
    @Override
    public String toString() {
        return this.elementEquivalence + ".pairwise()";
    }
}
