/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import java.util.Collection;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.bukkit.material.MaterialData;
import org.bukkit.metadata.Metadatable;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

public interface BlockState
extends Metadatable {
    @NotNull
    public Block getBlock();

    @Deprecated(forRemoval=true, since="1.13")
    @NotNull
    public MaterialData getData();

    @NotNull
    public BlockData getBlockData();

    @NotNull
    public BlockState copy();

    @NotNull
    public BlockState copy(@NotNull Location var1);

    @NotNull
    public Material getType();

    public byte getLightLevel();

    @NotNull
    public World getWorld();

    public int getX();

    public int getY();

    public int getZ();

    @NotNull
    public Location getLocation();

    @Contract(value="null -> null; !null -> !null")
    @Nullable
    public Location getLocation(@Nullable Location var1);

    @NotNull
    public Chunk getChunk();

    @Deprecated(forRemoval=true, since="1.13")
    public void setData(@NotNull MaterialData var1);

    public void setBlockData(@NotNull BlockData var1);

    public void setType(@NotNull Material var1);

    public boolean update();

    public boolean update(boolean var1);

    public boolean update(boolean var1, boolean var2);

    @Deprecated(since="1.6.2", forRemoval=true)
    public byte getRawData();

    @Deprecated(since="1.6.2", forRemoval=true)
    public void setRawData(byte var1);

    public boolean isPlaced();

    public boolean isCollidable();

    @NotNull
    default public @Unmodifiable Collection<ItemStack> getDrops() {
        return this.getDrops(null);
    }

    @NotNull
    default public @Unmodifiable Collection<ItemStack> getDrops(@Nullable ItemStack tool) {
        return this.getDrops(tool, null);
    }

    @NotNull
    public @Unmodifiable Collection<ItemStack> getDrops(@Nullable ItemStack var1, @Nullable Entity var2);

    public boolean isSuffocating();
}

