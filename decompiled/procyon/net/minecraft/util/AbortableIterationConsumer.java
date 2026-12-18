// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.util;

import java.util.function.Consumer;

@FunctionalInterface
public interface AbortableIterationConsumer<T>
{
    Continuation accept(final T p0);
    
    default <T> AbortableIterationConsumer<T> forConsumer(final Consumer<T> consumer) {
        return value -> {
            consumer.accept(value);
            return Continuation.CONTINUE;
        };
    }
    
    public enum Continuation
    {
        CONTINUE, 
        ABORT;
        
        public boolean shouldAbort() {
            return this == Continuation.ABORT;
        }
    }
}
