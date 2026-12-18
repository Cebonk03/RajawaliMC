// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.registry.data;

import io.papermc.paper.registry.RegistryBuilderFactory;
import java.util.function.Consumer;
import io.papermc.paper.registry.TypedKey;
import org.bukkit.JukeboxSong;
import io.papermc.paper.registry.RegistryBuilder;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Contract;
import org.bukkit.Sound;
import io.papermc.paper.registry.holder.RegistryHolder;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface JukeboxSongRegistryEntry
{
    @Contract(pure = true)
    RegistryHolder<Sound, SoundEventRegistryEntry> soundEvent();
    
    @Contract(pure = true)
    Component description();
    
    @Contract(pure = true)
    float lengthInSeconds();
    
    @Contract(pure = true)
    int comparatorOutput();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends JukeboxSongRegistryEntry, RegistryBuilder<JukeboxSong>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder soundEvent(final TypedKey<Sound> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder soundEvent(final Consumer<RegistryBuilderFactory<Sound, ? extends SoundEventRegistryEntry.Builder>> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder soundEvent(final RegistryHolder<Sound, SoundEventRegistryEntry> p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder description(final Component p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder lengthInSeconds(final float p0);
        
        @Contract(value = "_ -> this", mutates = "this")
        Builder comparatorOutput(final int p0);
    }
}
