// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.NonExtendable
public interface DataComponentView
{
    @Contract(pure = true)
    @ApiStatus.Experimental
     <T> T getData(final DataComponentType.Valued<T> p0);
    
    @Contract(value = "_, !null -> !null", pure = true)
    @ApiStatus.Experimental
     <T> T getDataOrDefault(final DataComponentType.Valued<? extends T> p0, final T p1);
    
    @Contract(pure = true)
    @ApiStatus.Experimental
    boolean hasData(final DataComponentType p0);
}
