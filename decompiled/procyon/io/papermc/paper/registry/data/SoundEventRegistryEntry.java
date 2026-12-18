// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import org.bukkit.Sound;
import io.papermc.paper.registry.RegistryBuilder;
import org.jetbrains.annotations.Contract;
import net.kyori.adventure.key.Key;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface SoundEventRegistryEntry
{
    @Contract(pure = true)
    Key location();
    
    @Contract(pure = true)
    Float fixedRange();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends SoundEventRegistryEntry, RegistryBuilder<Sound>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder location(final Key p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder fixedRange(final Float p0);
    }
}
