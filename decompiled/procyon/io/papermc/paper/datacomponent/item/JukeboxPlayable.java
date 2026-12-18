// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import org.jetbrains.annotations.Contract;
import org.bukkit.JukeboxSong;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface JukeboxPlayable
{
    @Contract(value = "_ -> new", pure = true)
    default Builder jukeboxPlayable(final JukeboxSong song) {
        return ItemComponentTypesBridge.bridge().jukeboxPlayable(song);
    }
    
    @Contract(pure = true)
    JukeboxSong jukeboxSong();
    
    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public interface Builder extends DataComponentBuilder<JukeboxPlayable>
    {
        @Contract(value = "_ -> this", mutates = "this")
        Builder jukeboxSong(final JukeboxSong p0);
    }
}
