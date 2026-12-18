// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Iterator;
import java.io.InvalidObjectException;
import java.io.ObjectInputStream;
import com.google.common.annotations.J2ktIncompatible;
import java.util.Collection;
import java.util.function.Consumer;
import java.util.Spliterator;
import com.google.errorprone.annotations.concurrent.LazyInit;
import java.util.EnumSet;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
final class ImmutableEnumSet<E extends Enum<E>> extends ImmutableSet<E>
{
    private final transient EnumSet<E> delegate;
    @LazyInit
    private transient int hashCode;
    
    static <E extends Enum<E>> ImmutableSet<E> asImmutable(final EnumSet<E> set) {
        switch (set.size()) {
            case 0: {
                return ImmutableSet.of();
            }
            case 1: {
                return ImmutableSet.of((E)Iterables.getOnlyElement((Iterable<E>)set));
            }
            default: {
                return new ImmutableEnumSet<E>(set);
            }
        }
    }
    
    private ImmutableEnumSet(final EnumSet<E> delegate) {
        this.delegate = delegate;
    }
    
    @Override
    boolean isPartialView() {
        return false;
    }
    
    @Override
    public UnmodifiableIterator<E> iterator() {
        return Iterators.unmodifiableIterator(this.delegate.iterator());
    }
    
    @Override
    public Spliterator<E> spliterator() {
        return this.delegate.spliterator();
    }
    
    @Override
    public void forEach(final Consumer<? super E> action) {
        this.delegate.forEach(action);
    }
    
    @Override
    public int size() {
        return this.delegate.size();
    }
    
    @Override
    public boolean contains(final Object object) {
        return this.delegate.contains(object);
    }
    
    @Override
    public boolean containsAll(Collection<?> collection) {
        if (collection instanceof ImmutableEnumSet) {
            collection = ((ImmutableEnumSet)collection).delegate;
        }
        return this.delegate.containsAll(collection);
    }
    
    @Override
    public boolean isEmpty() {
        return this.delegate.isEmpty();
    }
    
    @Override
    public boolean equals(Object object) {
        if (object == this) {
            return true;
        }
        if (object instanceof ImmutableEnumSet) {
            object = ((ImmutableEnumSet)object).delegate;
        }
        return this.delegate.equals(object);
    }
    
    @Override
    boolean isHashCodeFast() {
        return true;
    }
    
    @Override
    public int hashCode() {
        final int result = this.hashCode;
        return (result == 0) ? (this.hashCode = this.delegate.hashCode()) : result;
    }
    
    @Override
    public String toString() {
        return this.delegate.toString();
    }
    
    @J2ktIncompatible
    @Override
    Object writeReplace() {
        return new ImmutableEnumSet.EnumSerializedForm((EnumSet)this.delegate);
    }
    
    @J2ktIncompatible
    private void readObject(final ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("Use SerializedForm");
    }
}
