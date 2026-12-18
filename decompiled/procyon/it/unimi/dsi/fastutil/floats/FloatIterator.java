// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.floats;

import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.Objects;
import java.util.PrimitiveIterator;

public interface FloatIterator extends PrimitiveIterator<Float, FloatConsumer>
{
    float nextFloat();
    
    @Deprecated
    default Float next() {
        return this.nextFloat();
    }
    
    default void forEachRemaining(final FloatConsumer action) {
        Objects.requireNonNull(action);
        while (this.hasNext()) {
            action.accept(this.nextFloat());
        }
    }
    
    default void forEachRemaining(final DoubleConsumer action) {
        Objects.requireNonNull(action);
        FloatConsumer action2;
        if (action instanceof FloatConsumer) {
            action2 = (FloatConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            action2 = action::accept;
        }
        this.forEachRemaining(action2);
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
        this.forEachRemaining(action2);
    }
    
    default int skip(final int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Argument must be nonnegative: " + n);
        }
        int i = n;
        while (i-- != 0 && this.hasNext()) {
            this.nextFloat();
        }
        return n - i - 1;
    }
}
