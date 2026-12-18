// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Iterator;
import com.google.common.annotations.GwtIncompatible;
import com.google.common.annotations.J2ktIncompatible;
import com.google.common.base.Preconditions;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
final class SingletonImmutableSet<E> extends ImmutableSet<E>
{
    final transient E element;
    
    SingletonImmutableSet(final E element) {
        this.element = Preconditions.checkNotNull(element);
    }
    
    @Override
    public int size() {
        return 1;
    }
    
    @Override
    public boolean contains(final Object target) {
        return this.element.equals(target);
    }
    
    @Override
    public UnmodifiableIterator<E> iterator() {
        return Iterators.singletonIterator(this.element);
    }
    
    @Override
    public ImmutableList<E> asList() {
        return ImmutableList.of(this.element);
    }
    
    @Override
    boolean isPartialView() {
        return false;
    }
    
    @Override
    int copyIntoArray(final Object[] dst, final int offset) {
        dst[offset] = this.element;
        return offset + 1;
    }
    
    @Override
    public final int hashCode() {
        return this.element.hashCode();
    }
    
    @Override
    public String toString() {
        return '[' + this.element.toString() + ']';
    }
    
    @J2ktIncompatible
    @GwtIncompatible
    @Override
    Object writeReplace() {
        return super.writeReplace();
    }
}
