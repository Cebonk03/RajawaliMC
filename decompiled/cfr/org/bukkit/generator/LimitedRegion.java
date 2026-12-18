/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.generator;

import java.util.List;
import org.bukkit.Location;
import org.bukkit.RegionAccessor;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public interface LimitedRegion
extends RegionAccessor {
    public int getBuffer();

    public boolean isInRegion(@NotNull Location var1);

    public boolean isInRegion(int var1, int var2, int var3);

    @NotNull
    public List<BlockState> getTileEntities();

    default public void setBlockData(@NotNull Vector vector, @NotNull BlockData data) {
        this.setBlockData(vector.getBlockX(), vector.getBlockY(), vector.getBlockZ(), data);
    }

    public void setBlockState(int var1, int var2, int var3, @NotNull BlockState var4);

    default public void setBlockState(@NotNull Vector location, @NotNull BlockState state) {
        this.setBlockState(location.getBlockX(), location.getBlockY(), location.getBlockZ(), state);
    }

    @NotNull
    default public BlockState getBlockState(@NotNull Vector location) {
        return this.getBlockState(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public void scheduleBlockUpdate(int var1, int var2, int var3);

    default public void scheduleBlockUpdate(@NotNull Vector location) {
        this.scheduleBlockUpdate(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public void scheduleFluidUpdate(int var1, int var2, int var3);

    default public void scheduleFluidUpdate(@NotNull Vector location) {
        this.scheduleFluidUpdate(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    @NotNull
    public World getWorld();

    @NotNull
    default public BlockData getBlockData(@NotNull Vector vector) {
        return this.getBlockData(vector.getBlockX(), vector.getBlockY(), vector.getBlockZ());
    }

    public int getCenterChunkX();

    default public int getCenterBlockX() {
        return this.getCenterChunkX() << 4;
    }

    public int getCenterChunkZ();

    default public int getCenterBlockZ() {
        return this.getCenterChunkZ() << 4;
    }
}

