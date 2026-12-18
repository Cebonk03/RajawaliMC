/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.datacomponent.item;

import io.papermc.paper.datacomponent.DataComponentBuilder;
import io.papermc.paper.datacomponent.item.ItemComponentTypesBridge;
import org.bukkit.JukeboxSong;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Experimental
@ApiStatus.NonExtendable
public interface JukeboxPlayable {
    @Contract(value="_ -> new", pure=true)
    public static Builder jukeboxPlayable(JukeboxSong song) {
        return ItemComponentTypesBridge.bridge().jukeboxPlayable(song);
    }

    @Contract(pure=true)
    public JukeboxSong jukeboxSong();

    @ApiStatus.Experimental
    @ApiStatus.NonExtendable
    public static interface Builder
    extends DataComponentBuilder<JukeboxPlayable> {
        @Contract(value="_ -> this", mutates="this")
        public Builder jukeboxSong(JukeboxSong var1);
    }
}

