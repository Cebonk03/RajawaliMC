// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.SequencedCollection;
import java.util.RandomAccess;
import java.util.List;
import java.util.Deque;
import java.io.Serializable;

public interface ListAndDeque<T> extends Serializable, Cloneable, Deque<T>, List<T>, RandomAccess
{
    ListAndDeque<T> reversed();
    
    T getFirst();
    
    T getLast();
    
    void addFirst(final T p0);
    
    void addLast(final T p0);
    
    T removeFirst();
    
    T removeLast();
    
    default boolean offer(final T element) {
        return this.offerLast(element);
    }
    
    default T remove() {
        return this.removeFirst();
    }
    
    default T poll() {
        return this.pollFirst();
    }
    
    default T element() {
        return this.getFirst();
    }
    
    default T peek() {
        return this.peekFirst();
    }
    
    default void push(final T element) {
        this.addFirst(element);
    }
    
    default T pop() {
        return this.removeFirst();
    }
}
