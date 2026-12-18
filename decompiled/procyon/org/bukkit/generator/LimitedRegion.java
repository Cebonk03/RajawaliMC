// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.generator;

import org.bukkit.World;
import org.bukkit.block.data.BlockData;
import org.bukkit.util.Vector;
import org.bukkit.block.BlockState;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.bukkit.Location;
import org.bukkit.RegionAccessor;

public interface LimitedRegion extends RegionAccessor
{
    int getBuffer();
    
    boolean isInRegion(@NotNull final Location p0);
    
    boolean isInRegion(final int p0, final int p1, final int p2);
    
    @NotNull
    List<BlockState> getTileEntities();
    
    default void setBlockData(@NotNull final Vector vector, @NotNull final BlockData data) {
        this.setBlockData(vector.getBlockX(), vector.getBlockY(), vector.getBlockZ(), data);
    }
    
    void setBlockState(final int p0, final int p1, final int p2, @NotNull final BlockState p3);
    
    default void setBlockState(@NotNull final Vector location, @NotNull final BlockState state) {
        this.setBlockState(location.getBlockX(), location.getBlockY(), location.getBlockZ(), state);
    }
    
    @NotNull
    default BlockState getBlockState(@NotNull final Vector location) {
        return this.getBlockState(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
    
    void scheduleBlockUpdate(final int p0, final int p1, final int p2);
    
    default void scheduleBlockUpdate(@NotNull final Vector location) {
        this.scheduleBlockUpdate(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
    
    void scheduleFluidUpdate(final int p0, final int p1, final int p2);
    
    default void scheduleFluidUpdate(@NotNull final Vector location) {
        this.scheduleFluidUpdate(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
    
    @NotNull
    World getWorld();
    
    @NotNull
    default BlockData getBlockData(@NotNull final Vector vector) {
        return this.getBlockData(vector.getBlockX(), vector.getBlockY(), vector.getBlockZ());
    }
    
    int getCenterChunkX();
    
    default int getCenterBlockX() {
        return this.getCenterChunkX() << 4;
    }
    
    int getCenterChunkZ();
    
    default int getCenterBlockZ() {
        return this.getCenterChunkZ() << 4;
    }
}
