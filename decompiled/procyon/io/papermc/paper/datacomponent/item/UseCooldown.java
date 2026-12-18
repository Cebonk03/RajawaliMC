// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface UseCooldown
{
    @Contract(value = "_ -> new", pure = true)
    default Builder useCooldown(final float seconds) {
        return ItemComponentTypesBridge.bridge().useCooldown(seconds);
    }
    
    @Contract(pure = true)
    float seconds();
    
    @Contract(pure = true)
    Key cooldownGroup();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<UseCooldown>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder cooldownGroup(final Key p0);
    }
}
