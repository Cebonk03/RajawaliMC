// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface DataComponentBuilder<C>
{
    @Contract(value = "-> new", pure = true)
    C build();
}
