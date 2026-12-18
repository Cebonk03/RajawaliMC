/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import io.papermc.paper.block.TileStateInventoryHolder;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.JukeboxInventory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Jukebox
extends TileStateInventoryHolder {
    @NotNull
    public Material getPlaying();

    public void setPlaying(@Nullable Material var1);

    public boolean hasRecord();

    @NotNull
    public ItemStack getRecord();

    public void setRecord(@Nullable ItemStack var1);

    public boolean isPlaying();

    public boolean startPlaying();

    public void stopPlaying();

    public boolean eject();

    @Override
    @NotNull
    public JukeboxInventory getInventory();

    @Override
    @NotNull
    public JukeboxInventory getSnapshotInventory();
}

