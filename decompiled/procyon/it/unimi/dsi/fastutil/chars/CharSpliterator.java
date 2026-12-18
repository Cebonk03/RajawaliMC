// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.chars;

import java.util.Comparator;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.Spliterator;

public interface CharSpliterator extends Spliterator.OfPrimitive<Character, CharConsumer, CharSpliterator>
{
    @Deprecated
    default boolean tryAdvance(final Consumer<? super Character> action) {
        CharConsumer charConsumer;
        if (action instanceof CharConsumer) {
            charConsumer = (CharConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            charConsumer = action::accept;
        }
        return ((Spliterator.OfPrimitive<T, CharConsumer, T_SPLITR>)this).tryAdvance(charConsumer);
    }
    
    @Deprecated
    default void forEachRemaining(final Consumer<? super Character> action) {
        CharConsumer action2;
        if (action instanceof CharConsumer) {
            action2 = (CharConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            action2 = action::accept;
        }
        ((Spliterator.OfPrimitive<T, CharConsumer, T_SPLITR>)this).forEachRemaining(action2);
    }
    
    default long skip(final long n) {
        if (n < 0L) {
            throw new IllegalArgumentException("Argument must be nonnegative: " + n);
        }
        long i = n;
        while (i-- != 0L && ((Spliterator.OfPrimitive<T, CharConsumer, T_SPLITR>)this).tryAdvance(unused -> {})) {}
        return n - i - 1L;
    }
    
    CharSpliterator trySplit();
    
    default CharComparator getComparator() {
        throw new IllegalStateException();
    }
}
