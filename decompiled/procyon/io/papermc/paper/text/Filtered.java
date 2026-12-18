// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.text;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
public interface Filtered<T>
{
    @Contract(value = "_, _ -> new", pure = true)
    default <T> Filtered<T> of(final T raw, final T filtered) {
        @ApiStatus.Internal
        record Instance<T>(T raw, T filtered) implements Filtered<T> {}
        
        return new Instance<T>(raw, filtered);
    }
    
    @Contract(pure = true)
    T raw();
    
    @Contract(pure = true)
    T filtered();
}
