// 
// Decompiled by Procyon v0.6.0
// 

package com.google.common.collect;

import java.util.function.Predicate;
import java.util.function.Function;
import java.util.stream.IntStream;
import com.google.common.base.Preconditions;
import java.util.function.Consumer;
import java.util.Comparator;
import java.util.Spliterator;
import java.util.function.IntFunction;
import com.google.common.annotations.GwtCompatible;

@GwtCompatible
final class CollectSpliterators
{
    private CollectSpliterators() {
    }
    
    static <T> Spliterator<T> indexed(final int size, final int extraCharacteristics, final IntFunction<T> function) {
        return indexed(size, extraCharacteristics, function, null);
    }
    
    static <T> Spliterator<T> indexed(final int size, final int extraCharacteristics, final IntFunction<T> function, final Comparator<? super T> comparator) {
        if (comparator != null) {
            Preconditions.checkArgument((extraCharacteristics & 0x4) != 0x0);
        }
        final class WithCharacteristics implements Spliterator<T>
        {
            private final OfInt delegate = IntStream.range(0, size).spliterator();
            final /* synthetic */ Comparator val$comparator;
            
            WithCharacteristics(final OfInt delegate, final OfInt val$comparator) {
                this.val$comparator = (Comparator)val$comparator;
            }
            
            @Override
            public boolean tryAdvance(final Consumer<? super T> action) {
                return this.delegate.tryAdvance(i -> {
                    final Object val$function = function;
                    action.accept(function.apply(i));
                });
            }
            
            @Override
            public void forEachRemaining(final Consumer<? super T> action) {
                this.delegate.forEachRemaining(i -> {
                    final Object val$function = function;
                    action.accept(function.apply(i));
                });
            }
            
            @Override
            public Spliterator<T> trySplit() {
                final OfInt split = this.delegate.trySplit();
                return (split == null) ? null : new WithCharacteristics(split, function, extraCharacteristics, this.val$comparator);
            }
            
            @Override
            public long estimateSize() {
                return this.delegate.estimateSize();
            }
            
            @Override
            public int characteristics() {
                return 0x4050 | extraCharacteristics;
            }
            
            @Override
            public Comparator<? super T> getComparator() {
                if (this.hasCharacteristics(4)) {
                    return this.val$comparator;
                }
                throw new IllegalStateException();
            }
        }
        return new WithCharacteristics();
    }
    
    static <InElementT, OutElementT> Spliterator<OutElementT> map(final Spliterator<InElementT> fromSpliterator, final Function<? super InElementT, ? extends OutElementT> function) {
        Preconditions.checkNotNull(fromSpliterator);
        Preconditions.checkNotNull(function);
        return new Spliterator<OutElementT>() {
            @Override
            public boolean tryAdvance(final Consumer<? super OutElementT> action) {
                return fromSpliterator.tryAdvance(fromElement -> {
                    final Object val$function = function;
                    action.accept(function.apply(fromElement));
                });
            }
            
            @Override
            public void forEachRemaining(final Consumer<? super OutElementT> action) {
                fromSpliterator.forEachRemaining(fromElement -> {
                    final Object val$function = function;
                    action.accept(function.apply(fromElement));
                });
            }
            
            @Override
            public Spliterator<OutElementT> trySplit() {
                final Spliterator<InElementT> fromSplit = fromSpliterator.trySplit();
                return (Spliterator<OutElementT>)((fromSplit != null) ? CollectSpliterators.map((Spliterator<Object>)fromSplit, (Function<? super Object, ?>)function) : null);
            }
            
            @Override
            public long estimateSize() {
                return fromSpliterator.estimateSize();
            }
            
            @Override
            public int characteristics() {
                return fromSpliterator.characteristics() & 0xFFFFFEFA;
            }
        };
    }
    
    static <T> Spliterator<T> filter(final Spliterator<T> fromSpliterator, final Predicate<? super T> predicate) {
        Preconditions.checkNotNull(fromSpliterator);
        Preconditions.checkNotNull(predicate);
        return (Spliterator<T>)new CollectSpliterators.Splitr((Spliterator)fromSpliterator, (Predicate)predicate);
    }
    
    static <InElementT, OutElementT> Spliterator<OutElementT> flatMap(final Spliterator<InElementT> fromSpliterator, final Function<? super InElementT, Spliterator<OutElementT>> function, final int topCharacteristics, final long topSize) {
        Preconditions.checkArgument((topCharacteristics & 0x4000) == 0x0, (Object)"flatMap does not support SUBSIZED characteristic");
        Preconditions.checkArgument((topCharacteristics & 0x4) == 0x0, (Object)"flatMap does not support SORTED characteristic");
        Preconditions.checkNotNull(fromSpliterator);
        Preconditions.checkNotNull(function);
        return (Spliterator<OutElementT>)new CollectSpliterators.FlatMapSpliteratorOfObject((Spliterator)null, (Spliterator)fromSpliterator, (Function)function, topCharacteristics, topSize);
    }
    
    static <InElementT> Spliterator.OfInt flatMapToInt(final Spliterator<InElementT> fromSpliterator, final Function<? super InElementT, Spliterator.OfInt> function, final int topCharacteristics, final long topSize) {
        Preconditions.checkArgument((topCharacteristics & 0x4000) == 0x0, (Object)"flatMap does not support SUBSIZED characteristic");
        Preconditions.checkArgument((topCharacteristics & 0x4) == 0x0, (Object)"flatMap does not support SORTED characteristic");
        Preconditions.checkNotNull(fromSpliterator);
        Preconditions.checkNotNull(function);
        return (Spliterator.OfInt)new CollectSpliterators.FlatMapSpliteratorOfInt((Spliterator.OfInt)null, (Spliterator)fromSpliterator, (Function)function, topCharacteristics, topSize);
    }
    
    static <InElementT> Spliterator.OfLong flatMapToLong(final Spliterator<InElementT> fromSpliterator, final Function<? super InElementT, Spliterator.OfLong> function, final int topCharacteristics, final long topSize) {
        Preconditions.checkArgument((topCharacteristics & 0x4000) == 0x0, (Object)"flatMap does not support SUBSIZED characteristic");
        Preconditions.checkArgument((topCharacteristics & 0x4) == 0x0, (Object)"flatMap does not support SORTED characteristic");
        Preconditions.checkNotNull(fromSpliterator);
        Preconditions.checkNotNull(function);
        return (Spliterator.OfLong)new CollectSpliterators.FlatMapSpliteratorOfLong((Spliterator.OfLong)null, (Spliterator)fromSpliterator, (Function)function, topCharacteristics, topSize);
    }
    
    static <InElementT> Spliterator.OfDouble flatMapToDouble(final Spliterator<InElementT> fromSpliterator, final Function<? super InElementT, Spliterator.OfDouble> function, final int topCharacteristics, final long topSize) {
        Preconditions.checkArgument((topCharacteristics & 0x4000) == 0x0, (Object)"flatMap does not support SUBSIZED characteristic");
        Preconditions.checkArgument((topCharacteristics & 0x4) == 0x0, (Object)"flatMap does not support SORTED characteristic");
        Preconditions.checkNotNull(fromSpliterator);
        Preconditions.checkNotNull(function);
        return (Spliterator.OfDouble)new CollectSpliterators.FlatMapSpliteratorOfDouble((Spliterator.OfDouble)null, (Spliterator)fromSpliterator, (Function)function, topCharacteristics, topSize);
    }
}
