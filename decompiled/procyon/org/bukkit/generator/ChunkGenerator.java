// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.generator;

import org.bukkit.block.data.BlockData;
import org.bukkit.material.MaterialData;
import org.bukkit.block.Biome;
import org.bukkit.Location;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.block.Block;
import org.bukkit.Material;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.HeightMap;
import org.jetbrains.annotations.Nullable;
import java.util.Random;
import org.jetbrains.annotations.NotNull;

public abstract class ChunkGenerator
{
    public void generateNoise(@NotNull final WorldInfo worldInfo, @NotNull final Random random, final int chunkX, final int chunkZ, @NotNull final ChunkData chunkData) {
    }
    
    public void generateSurface(@NotNull final WorldInfo worldInfo, @NotNull final Random random, final int chunkX, final int chunkZ, @NotNull final ChunkData chunkData) {
    }
    
    public void generateBedrock(@NotNull final WorldInfo worldInfo, @NotNull final Random random, final int chunkX, final int chunkZ, @NotNull final ChunkData chunkData) {
    }
    
    public void generateCaves(@NotNull final WorldInfo worldInfo, @NotNull final Random random, final int chunkX, final int chunkZ, @NotNull final ChunkData chunkData) {
    }
    
    @Nullable
    public BiomeProvider getDefaultBiomeProvider(@NotNull final WorldInfo worldInfo) {
        return null;
    }
    
    public int getBaseHeight(@NotNull final WorldInfo worldInfo, @NotNull final Random random, final int x, final int z, @NotNull final HeightMap heightMap) {
        throw new UnsupportedOperationException("Not implemented");
    }
    
    @Deprecated(since = "1.17.1")
    @NotNull
    public ChunkData generateChunkData(@NotNull final World world, @NotNull final Random random, final int x, final int z, @NotNull final BiomeGrid biome) {
        throw new UnsupportedOperationException("Not implemented, no longer needed");
    }
    
    @Deprecated(since = "1.17.1")
    @NotNull
    protected final ChunkData createChunkData(@NotNull final World world) {
        return Bukkit.getServer().createChunkData(world);
    }
    
    public boolean canSpawn(@NotNull final World world, final int x, final int z) {
        final Block highest = world.getBlockAt(x, world.getHighestBlockYAt(x, z), z);
        switch (world.getEnvironment()) {
            case NETHER: {
                return true;
            }
            case THE_END: {
                return highest.getType() != Material.AIR && highest.getType() != Material.WATER && highest.getType() != Material.LAVA;
            }
            default: {
                return highest.getType() == Material.SAND || highest.getType() == Material.GRAVEL;
            }
        }
    }
    
    @NotNull
    public List<BlockPopulator> getDefaultPopulators(@NotNull final World world) {
        return new ArrayList<BlockPopulator>();
    }
    
    @Nullable
    public Location getFixedSpawnLocation(@NotNull final World world, @NotNull final Random random) {
        return null;
    }
    
    @Deprecated(since = "1.17.1")
    public boolean isParallelCapable() {
        return false;
    }
    
    public boolean shouldGenerateNoise() {
        return false;
    }
    
    public boolean shouldGenerateNoise(@NotNull final WorldInfo worldInfo, @NotNull final Random random, final int chunkX, final int chunkZ) {
        return this.shouldGenerateNoise();
    }
    
    public boolean shouldGenerateSurface() {
        return false;
    }
    
    public boolean shouldGenerateSurface(@NotNull final WorldInfo worldInfo, @NotNull final Random random, final int chunkX, final int chunkZ) {
        return this.shouldGenerateSurface();
    }
    
    @Deprecated(since = "1.19.2")
    public boolean shouldGenerateBedrock() {
        return false;
    }
    
    public boolean shouldGenerateCaves() {
        return false;
    }
    
    public boolean shouldGenerateCaves(@NotNull final WorldInfo worldInfo, @NotNull final Random random, final int chunkX, final int chunkZ) {
        return this.shouldGenerateCaves();
    }
    
    public boolean shouldGenerateDecorations() {
        return false;
    }
    
    public boolean shouldGenerateDecorations(@NotNull final WorldInfo worldInfo, @NotNull final Random random, final int chunkX, final int chunkZ) {
        return this.shouldGenerateDecorations();
    }
    
    public boolean shouldGenerateMobs() {
        return false;
    }
    
    public boolean shouldGenerateMobs(@NotNull final WorldInfo worldInfo, @NotNull final Random random, final int chunkX, final int chunkZ) {
        return this.shouldGenerateMobs();
    }
    
    public boolean shouldGenerateStructures() {
        return false;
    }
    
    public boolean shouldGenerateStructures(@NotNull final WorldInfo worldInfo, @NotNull final Random random, final int chunkX, final int chunkZ) {
        return this.shouldGenerateStructures();
    }
    
    public interface ChunkData
    {
        int getMinHeight();
        
        int getMaxHeight();
        
        @NotNull
        Biome getBiome(final int p0, final int p1, final int p2);
        
        void setBlock(final int p0, final int p1, final int p2, @NotNull final Material p3);
        
        @Deprecated
        void setBlock(final int p0, final int p1, final int p2, @NotNull final MaterialData p3);
        
        void setBlock(final int p0, final int p1, final int p2, @NotNull final BlockData p3);
        
        void setRegion(final int p0, final int p1, final int p2, final int p3, final int p4, final int p5, @NotNull final Material p6);
        
        @Deprecated
        void setRegion(final int p0, final int p1, final int p2, final int p3, final int p4, final int p5, @NotNull final MaterialData p6);
        
        void setRegion(final int p0, final int p1, final int p2, final int p3, final int p4, final int p5, @NotNull final BlockData p6);
        
        @NotNull
        Material getType(final int p0, final int p1, final int p2);
        
        @Deprecated
        @NotNull
        MaterialData getTypeAndData(final int p0, final int p1, final int p2);
        
        @NotNull
        BlockData getBlockData(final int p0, final int p1, final int p2);
        
        @Deprecated(since = "1.8.8")
        byte getData(final int p0, final int p1, final int p2);
        
        int getHeight(@NotNull final HeightMap p0, final int p1, final int p2);
    }
    
    @Deprecated(since = "1.17.1")
    public interface BiomeGrid
    {
        @Deprecated(since = "1.15")
        @NotNull
        Biome getBiome(final int p0, final int p1);
        
        @NotNull
        Biome getBiome(final int p0, final int p1, final int p2);
        
        @Deprecated(since = "1.15")
        void setBiome(final int p0, final int p1, @NotNull final Biome p2);
        
        void setBiome(final int p0, final int p1, final int p2, @NotNull final Biome p3);
    }
}
