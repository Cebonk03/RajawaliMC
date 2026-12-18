// 
// Decompiled by Procyon v0.6.0
// 

package it.unimi.dsi.fastutil.bytes;

import java.util.Iterator;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.Objects;
import it.unimi.dsi.fastutil.ints.IntSpliterators;
import it.unimi.dsi.fastutil.ints.IntSpliterator;
import it.unimi.dsi.fastutil.ints.IntIterators;
import it.unimi.dsi.fastutil.ints.IntIterator;

public interface ByteIterable extends Iterable<Byte>
{
    ByteIterator iterator();
    
    default IntIterator intIterator() {
        return IntIterators.wrap(this.iterator());
    }
    
    default ByteSpliterator spliterator() {
        return ByteSpliterators.asSpliteratorUnknownSize(this.iterator(), 0);
    }
    
    default IntSpliterator intSpliterator() {
        return IntSpliterators.wrap(this.spliterator());
    }
    
    default void forEach(final ByteConsumer action) {
        Objects.requireNonNull(action);
        this.iterator().forEachRemaining(action);
    }
    
    default void forEach(final IntConsumer action) {
        Objects.requireNonNull(action);
        ByteConsumer action2;
        if (action instanceof ByteConsumer) {
            action2 = (ByteConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            action2 = action::accept;
        }
        this.forEach(action2);
    }
    
    @Deprecated
    default void forEach(final Consumer<? super Byte> action) {
        Objects.requireNonNull(action);
        ByteConsumer action2;
        if (action instanceof ByteConsumer) {
            action2 = (ByteConsumer)action;
        }
        else {
            Objects.requireNonNull(action);
            action2 = action::accept;
        }
        this.forEach(action2);
    }
}
