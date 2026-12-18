// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.chars;

import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.Objects;
import java.util.PrimitiveIterator;

public interface CharIterator extends PrimitiveIterator<Character, CharConsumer>
{
    char nextChar();
    
    @Deprecated
    default Character next() {
        return this.nextChar();
    }
    
    default void forEachRemaining(final CharConsumer action) {
        Objects.requireNonNull(action);
        while (this.hasNext()) {
            action.accept(this.nextChar());
        }
    }
    
    default void forEachRemaining(final IntConsumer action) {
        Objects.requireNonNull(action);
        CharConsumer action2;
        if (action instanceof CharConsumer) {
            action2 = (CharConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            action2 = action::accept;
        }
        this.forEachRemaining(action2);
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
        this.forEachRemaining(action2);
    }
    
    default int skip(final int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Argument must be nonnegative: " + n);
        }
        int i = n;
        while (i-- != 0 && this.hasNext()) {
            this.nextChar();
        }
        return n - i - 1;
    }
}
