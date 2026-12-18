// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.doubles;

import java.util.Iterator;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.function.DoubleConsumer;

public interface DoubleIterable extends Iterable<Double>
{
    DoubleIterator iterator();
    
    default DoubleIterator doubleIterator() {
        return this.iterator();
    }
    
    default DoubleSpliterator spliterator() {
        return DoubleSpliterators.asSpliteratorUnknownSize(this.iterator(), 0);
    }
    
    default DoubleSpliterator doubleSpliterator() {
        return this.spliterator();
    }
    
    default void forEach(final DoubleConsumer action) {
        Objects.requireNonNull(action);
        this.iterator().forEachRemaining(action);
    }
    
    default void forEach(final it.unimi.dsi.fastutil.doubles.DoubleConsumer action) {
        this.forEach((DoubleConsumer)action);
    }
    
    @Deprecated
    default void forEach(final Consumer<? super Double> action) {
        Objects.requireNonNull(action);
        DoubleConsumer action2;
        if (action instanceof DoubleConsumer) {
            action2 = (DoubleConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            action2 = action::accept;
        }
        this.forEach(action2);
    }
}
