// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.floats;

import java.util.Comparator;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.Spliterator;

public interface FloatSpliterator extends Spliterator.OfPrimitive<Float, FloatConsumer, FloatSpliterator>
{
    @Deprecated
    default boolean tryAdvance(final Consumer<? super Float> action) {
        FloatConsumer floatConsumer;
        if (action instanceof FloatConsumer) {
            floatConsumer = (FloatConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            floatConsumer = action::accept;
        }
        return ((Spliterator.OfPrimitive<T, FloatConsumer, T_SPLITR>)this).tryAdvance(floatConsumer);
    }
    
    @Deprecated
    default void forEachRemaining(final Consumer<? super Float> action) {
        FloatConsumer action2;
        if (action instanceof FloatConsumer) {
            action2 = (FloatConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            action2 = action::accept;
        }
        ((Spliterator.OfPrimitive<T, FloatConsumer, T_SPLITR>)this).forEachRemaining(action2);
    }
    
    default long skip(final long n) {
        if (n < 0L) {
            throw new IllegalArgumentException("Argument must be nonnegative: " + n);
        }
        long i = n;
        while (i-- != 0L && ((Spliterator.OfPrimitive<T, FloatConsumer, T_SPLITR>)this).tryAdvance(unused -> {})) {}
        return n - i - 1L;
    }
    
    FloatSpliterator trySplit();
    
    default FloatComparator getComparator() {
        throw new IllegalStateException();
    }
}
