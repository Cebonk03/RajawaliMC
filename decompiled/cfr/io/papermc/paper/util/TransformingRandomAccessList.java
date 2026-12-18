/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.util;

import com.google.common.base.Preconditions;
import java.util.AbstractList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.RandomAccess;
import java.util.function.Function;
import java.util.function.Predicate;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
public final class TransformingRandomAccessList<F, T>
extends AbstractList<T>
implements RandomAccess {
    final List<F> fromList;
    final Function<? super F, ? extends T> toFunction;
    final Function<? super T, ? extends F> fromFunction;
    private static transient /* synthetic */ String EZLMAdtJwD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public TransformingRandomAccessList(List<F> fromList, Function<? super F, ? extends T> toFunction, Function<? super T, ? extends F> fromFunction) {
        this.fromList = Preconditions.checkNotNull(fromList);
        this.toFunction = Preconditions.checkNotNull(toFunction);
        this.fromFunction = Preconditions.checkNotNull(fromFunction);
    }

    @Override
    public void clear() {
        this.fromList.clear();
    }

    @Override
    public T get(int index) {
        return this.toFunction.apply(this.fromList.get(index));
    }

    @Override
    public Iterator<T> iterator() {
        return this.listIterator();
    }

    @Override
    public ListIterator<T> listIterator(int index) {
        return new TransformedListIterator<F, T>(this.fromList.listIterator(index)){
            private static transient /* synthetic */ String eAYtZtiwBe = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

            @Override
            T transform(F from) {
                return TransformingRandomAccessList.this.toFunction.apply(from);
            }

            @Override
            F transformBack(T from) {
                return TransformingRandomAccessList.this.fromFunction.apply(from);
            }
        };
    }

    @Override
    public boolean isEmpty() {
        return this.fromList.isEmpty();
    }

    @Override
    public boolean removeIf(Predicate<? super T> filter) {
        Preconditions.checkNotNull(filter);
        return this.fromList.removeIf((? super E element) -> filter.test((T)this.toFunction.apply(element)));
    }

    @Override
    public T remove(int index) {
        return this.toFunction.apply(this.fromList.remove(index));
    }

    @Override
    public int size() {
        return this.fromList.size();
    }

    @Override
    public T set(int i, T t) {
        return this.toFunction.apply(this.fromList.set(i, this.fromFunction.apply(t)));
    }

    @Override
    public void add(int i, T t) {
        this.fromList.add(i, this.fromFunction.apply(t));
    }

    static abstract class TransformedListIterator<F, T>
    implements ListIterator<T>,
    Iterator<T> {
        final Iterator<F> backingIterator;

        TransformedListIterator(ListIterator<F> backingIterator) {
            this.backingIterator = Preconditions.checkNotNull(backingIterator);
        }

        private ListIterator<F> backingIterator() {
            return TransformedListIterator.cast(this.backingIterator);
        }

        static <A> ListIterator<A> cast(Iterator<A> iterator) {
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
        public void set(T element) {
            this.backingIterator().set(this.transformBack(element));
        }

        @Override
        public void add(T element) {
            this.backingIterator().add(this.transformBack(element));
        }

        abstract T transform(F var1);

        abstract F transformBack(T var1);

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

