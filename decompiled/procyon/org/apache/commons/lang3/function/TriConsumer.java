// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.commons.lang3.function;

import java.util.Objects;

@FunctionalInterface
public interface TriConsumer<T, U, V>
{
    void accept(final T p0, final U p1, final V p2);
    
    default TriConsumer<T, U, V> andThen(final TriConsumer<? super T, ? super U, ? super V> after) {
        Objects.requireNonNull(after);
        return (t, u, v) -> {
            this.accept(t, u, v);
            after.accept(t, u, v);
        };
    }
}
