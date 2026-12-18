// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.doubles;

import java.util.Objects;
import java.util.function.Consumer;
import java.util.PrimitiveIterator;

public interface DoubleIterator extends PrimitiveIterator.OfDouble
{
    double nextDouble();
    
    @Deprecated
    default Double next() {
        return this.nextDouble();
    }
    
    default void forEachRemaining(final DoubleConsumer action) {
        this.forEachRemaining((java.util.function.DoubleConsumer)action);
    }
    
    @Deprecated
    default void forEachRemaining(final Consumer<? super Double> action) {
        java.util.function.DoubleConsumer action2;
        if (action instanceof java.util.function.DoubleConsumer) {
            action2 = (java.util.function.DoubleConsumer)action;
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
            this.nextDouble();
        }
        return n - i - 1;
    }
}
