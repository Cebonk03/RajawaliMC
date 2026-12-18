// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import java.util.function.ObjIntConsumer;
import java.util.Set;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.google.errorprone.annotations.CompatibleWith;
import com.google.common.annotations.GwtCompatible;
import java.util.Collection;

@GwtCompatible
public interface Multiset<E> extends Collection<E>
{
    int size();
    
    int count(@CompatibleWith("E") final Object element);
    
    @CanIgnoreReturnValue
    int add(@ParametricNullness final E element, final int occurrences);
    
    @CanIgnoreReturnValue
    boolean add(@ParametricNullness final E element);
    
    @CanIgnoreReturnValue
    int remove(@CompatibleWith("E") final Object element, final int occurrences);
    
    @CanIgnoreReturnValue
    boolean remove(final Object element);
    
    @CanIgnoreReturnValue
    int setCount(@ParametricNullness final E element, final int count);
    
    @CanIgnoreReturnValue
    boolean setCount(@ParametricNullness final E element, final int oldCount, final int newCount);
    
    Set<E> elementSet();
    
    Set<Multiset.Entry<E>> entrySet();
    
    default void forEachEntry(final ObjIntConsumer<? super E> action) {
        Preconditions.checkNotNull(action);
        this.entrySet().forEach(entry -> action.accept(entry.getElement(), entry.getCount()));
    }
    
    boolean equals(final Object object);
    
    int hashCode();
    
    String toString();
    
    Iterator<E> iterator();
    
    boolean contains(final Object element);
    
    boolean containsAll(final Collection<?> elements);
    
    @CanIgnoreReturnValue
    boolean removeAll(final Collection<?> c);
    
    @CanIgnoreReturnValue
    boolean retainAll(final Collection<?> c);
    
    default void forEach(final Consumer<? super E> action) {
        Preconditions.checkNotNull(action);
        this.entrySet().forEach(entry -> {
            final E elem = (E)entry.getElement();
            for (int count = entry.getCount(), i = 0; i < count; ++i) {
                action.accept(elem);
            }
        });
    }
    
    default Spliterator<E> spliterator() {
        return Multisets.spliteratorImpl(this);
    }
}
