// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.meta.components;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.Nullable;
import org.bukkit.JukeboxSong;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.configuration.serialization.ConfigurationSerializable;

@ApiStatus.Experimental
public interface JukeboxPlayableComponent extends ConfigurationSerializable
{
    @Nullable
    JukeboxSong getSong();
    
    @NotNull
    NamespacedKey getSongKey();
    
    void setSong(@NotNull final JukeboxSong p0);
    
    void setSongKey(@NotNull final NamespacedKey p0);
    
    @Deprecated(since = "1.21.5", forRemoval = true)
    @Contract("-> true")
    default boolean isShowInTooltip() {
        return true;
    }
    
    @Deprecated(since = "1.21.5", forRemoval = true)
    default void setShowInTooltip(final boolean show) {
    }
}
