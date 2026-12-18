// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit;

import org.bukkit.block.Biome;
import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.NotNull;

public interface ChunkSnapshot
{
    int getX();
    
    int getZ();
    
    @NotNull
    String getWorldName();
    
    @NotNull
    Material getBlockType(final int p0, final int p1, final int p2);
    
    @NotNull
    BlockData getBlockData(final int p0, final int p1, final int p2);
    
    @Deprecated(since = "1.6.2", forRemoval = true)
    int getData(final int p0, final int p1, final int p2);
    
    int getBlockSkyLight(final int p0, final int p1, final int p2);
    
    int getBlockEmittedLight(final int p0, final int p1, final int p2);
    
    int getHighestBlockYAt(final int p0, final int p1);
    
    @Deprecated(since = "1.15")
    @NotNull
    Biome getBiome(final int p0, final int p1);
    
    @NotNull
    Biome getBiome(final int p0, final int p1, final int p2);
    
    @Deprecated(since = "1.15")
    double getRawBiomeTemperature(final int p0, final int p1);
    
    double getRawBiomeTemperature(final int p0, final int p1, final int p2);
    
    long getCaptureFullTime();
    
    boolean isSectionEmpty(final int p0);
    
    boolean contains(@NotNull final BlockData p0);
    
    boolean contains(@NotNull final Biome p0);
}
