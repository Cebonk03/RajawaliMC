// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import io.papermc.paper.registry.RegistryBuilderFactory;
import java.util.function.Consumer;
import io.papermc.paper.registry.TypedKey;
import org.bukkit.MusicInstrument;
import io.papermc.paper.registry.RegistryBuilder;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import org.bukkit.Sound;
import io.papermc.paper.registry.holder.RegistryHolder;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface InstrumentRegistryEntry
{
    @Contract(pure = true)
    RegistryHolder<Sound, SoundEventRegistryEntry> soundEvent();
    
    @Contract(pure = true)
    float duration();
    
    @Contract(pure = true)
    float range();
    
    @Contract(pure = true)
    Component description();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends InstrumentRegistryEntry, RegistryBuilder<MusicInstrument>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder soundEvent(final TypedKey<Sound> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder soundEvent(final Consumer<RegistryBuilderFactory<Sound, ? extends SoundEventRegistryEntry.Builder>> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder soundEvent(final RegistryHolder<Sound, SoundEventRegistryEntry> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder duration(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder range(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder description(final Component p0);
    }
}
