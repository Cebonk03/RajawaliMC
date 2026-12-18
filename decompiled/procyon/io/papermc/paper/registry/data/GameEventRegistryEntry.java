// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import org.jetbrains.annotations.Contract;
import org.bukkit.GameEvent;
import io.papermc.paper.registry.RegistryBuilder;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface GameEventRegistryEntry
{
    int range();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends GameEventRegistryEntry, RegistryBuilder<GameEvent>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder range(final int p0);
    }
}
