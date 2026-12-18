// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.chars;

import java.util.Iterator;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.Objects;
import it.unimi.dsi.fastutil.ints.IntSpliterators;
import it.unimi.dsi.fastutil.ints.IntSpliterator;
import it.unimi.dsi.fastutil.ints.IntIterators;
import it.unimi.dsi.fastutil.ints.IntIterator;

public interface CharIterable extends Iterable<Character>
{
    CharIterator iterator();
    
    default IntIterator intIterator() {
        return IntIterators.wrap(this.iterator());
    }
    
    default CharSpliterator spliterator() {
        return CharSpliterators.asSpliteratorUnknownSize(this.iterator(), 0);
    }
    
    default IntSpliterator intSpliterator() {
        return IntSpliterators.wrap(this.spliterator());
    }
    
    default void forEach(final CharConsumer action) {
        Objects.requireNonNull(action);
        this.iterator().forEachRemaining(action);
    }
    
    default void forEach(final IntConsumer action) {
        Objects.requireNonNull(action);
        CharConsumer action2;
        if (action instanceof CharConsumer) {
            action2 = (CharConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            action2 = action::accept;
        }
        this.forEach(action2);
    }
    
    @Deprecated
    default void forEach(final Consumer<? super Character> action) {
        Objects.requireNonNull(action);
        CharConsumer action2;
        if (action instanceof CharConsumer) {
            action2 = (CharConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            action2 = action::accept;
        }
        this.forEach(action2);
    }
}
