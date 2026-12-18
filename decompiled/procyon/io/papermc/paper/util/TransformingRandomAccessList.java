// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.util;

import java.util.function.Predicate;
import java.util.ListIterator;
import java.util.Iterator;
import com.google.common.base.Preconditions;
import java.util.function.Function;
import java.util.List;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import java.util.RandomAccess;
import java.util.AbstractList;

@NullMarked
@ApiStatus.Internal
public final class TransformingRandomAccessList<F, T> extends AbstractList<T> implements RandomAccess
{
    final List<F> fromList;
    final Function<? super F, ? extends T> toFunction;
    final Function<? super T, ? extends F> fromFunction;
    
    public TransformingRandomAccessList(final List<F> fromList, final Function<? super F, ? extends T> toFunction, final Function<? super T, ? extends F> fromFunction) {
        this.fromList = Preconditions.checkNotNull(fromList);
        this.toFunction = Preconditions.checkNotNull(toFunction);
        this.fromFunction = Preconditions.checkNotNull(fromFunction);
    }
    
    @Override
    public void clear() {
        this.fromList.clear();
    }
    
    @Override
    public T get(final int index) {
        return (T)this.toFunction.apply(this.fromList.get(index));
    }
    
    @Override
    public Iterator<T> iterator() {
        return this.listIterator();
    }
    
    @Override
    public ListIterator<T> listIterator(final int index) {
        return new TransformedListIterator<F, T>(this.fromList.listIterator(index)) {
            @Override
            T transform(final F from) {
                return (T)TransformingRandomAccessList.this.toFunction.apply(from);
            }
            
            @Override
            F transformBack(final T from) {
                return (F)TransformingRandomAccessList.this.fromFunction.apply(from);
            }
        };
    }
    
    @Override
    public boolean isEmpty() {
        return this.fromList.isEmpty();
    }
    
    @Override
    public boolean removeIf(final Predicate<? super T> filter) {
        Preconditions.checkNotNull(filter);
        return this.fromList.removeIf(element -> filter.test(this.toFunction.apply((Object)element)));
    }
    
    @Override
    public T remove(final int index) {
        return (T)this.toFunction.apply(this.fromList.remove(index));
    }
    
    @Override
    public int size() {
        return this.fromList.size();
    }
    
    @Override
    public T set(final int i, final T t) {
        return (T)this.toFunction.apply(this.fromList.set(i, (F)this.fromFunction.apply(t)));
    }
    
    @Override
    public void add(final int i, final T t) {
        this.fromList.add(i, (F)this.fromFunction.apply(t));
    }
    
    abstract static class TransformedListIterator<F, T> implements ListIterator<T>, Iterator<T>
    {
        final Iterator<F> backingIterator;
        
        TransformedListIterator(final ListIterator<F> backingIterator) {
            this.backingIterator = Preconditions.checkNotNull(backingIterator);
        }
        
        private ListIterator<F> backingIterator() {
            return cast(this.backingIterator);
        }
        
        static <A> ListIterator<A> cast(final Iterator<A> iterator) {
            return (ListIterator)iterator;
        }
        
        @Override
        public final boolean hasPrevious() {
            return this.backingIterator().hasPrevious();
        }
        
        @Override
        public final T previous() {
            return this.transform(this.backingIterator().previous());
        }
        
        @Override
        public final int nextIndex() {
            return this.backingIterator().nextIndex();
        }
        
        @Override
        public final int previousIndex() {
            return this.backingIterator().previousIndex();
        }
        
        @Override
        public void set(final T element) {
            this.backingIterator().set(this.transformBack(element));
        }
        
        @Override
        public void add(final T element) {
            this.backingIterator().add(this.transformBack(element));
        }
        
        abstract T transform(final F p0);
        
        abstract F transformBack(final T p0);
        
        @Override
        public final boolean hasNext() {
            return this.backingIterator.hasNext();
        }
        
        @Override
        public final T next() {
            return this.transform(this.backingIterator.next());
        }
        
        @Override
        public final void remove() {
            this.backingIterator.remove();
        }
    }
}
