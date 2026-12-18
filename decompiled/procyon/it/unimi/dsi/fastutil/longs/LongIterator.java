// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.longs;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.PrimitiveIterator;

public interface LongIterator extends PrimitiveIterator.OfLong
{
    long nextLong();
    
    @Deprecated
    default Long next() {
        return this.nextLong();
    }
    
    default void forEachRemaining(final LongConsumer action) {
        this.forEachRemaining((java.util.function.LongConsumer)action);
    }
    
    @Deprecated
    default void forEachRemaining(final Consumer<? super Long> action) {
        java.util.function.LongConsumer action2;
        if (action instanceof java.util.function.LongConsumer) {
            action2 = (java.util.function.LongConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            action2 = action::accept;
        }
        this.forEachRemaining(action2);
    }
    
    default int skip(final int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Argument must be nonnegative: " + n);
        }
        int i = n;
        while (i-- != 0 && this.hasNext()) {
            this.nextLong();
        }
        return n - i - 1;
    }
}
