// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.booleans;

import java.util.Iterator;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.Objects;

public interface BooleanIterable extends Iterable<Boolean>
{
    BooleanIterator iterator();
    
    default BooleanSpliterator spliterator() {
        return BooleanSpliterators.asSpliteratorUnknownSize(this.iterator(), 0);
    }
    
    default void forEach(final BooleanConsumer action) {
        Objects.requireNonNull(action);
        this.iterator().forEachRemaining(action);
    }
    
    @Deprecated
    default void forEach(final Consumer<? super Boolean> action) {
        Objects.requireNonNull(action);
        BooleanConsumer action2;
        if (action instanceof BooleanConsumer) {
            action2 = (BooleanConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            action2 = action::accept;
        }
        this.forEach(action2);
    }
}
