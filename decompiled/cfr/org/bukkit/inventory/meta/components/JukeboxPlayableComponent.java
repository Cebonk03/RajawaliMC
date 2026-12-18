/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory.meta.components;

import org.bukkit.JukeboxSong;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.serialization.ConfigurationSerializable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Experimental
public interface JukeboxPlayableComponent
extends ConfigurationSerializable {
    @Nullable
    public JukeboxSong getSong();

    @NotNull
    public NamespacedKey getSongKey();

    public void setSong(@NotNull JukeboxSong var1);

    public void setSongKey(@NotNull NamespacedKey var1);

    @Deprecated(since="1.21.5", forRemoval=true)
    @Contract(value="-> true")
    default public boolean isShowInTooltip() {
        return true;
    }

    @Deprecated(since="1.21.5", forRemoval=true)
    default public void setShowInTooltip(boolean show) {
    }
}

