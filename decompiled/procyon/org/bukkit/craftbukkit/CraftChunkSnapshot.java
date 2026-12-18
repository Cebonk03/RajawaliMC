// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit;

import net.minecraft.core.BlockPos;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.Material;
import org.bukkit.craftbukkit.block.CraftBiome;
import java.util.function.Predicate;
import com.google.common.base.Predicates;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import com.google.common.base.Preconditions;
import org.bukkit.block.data.BlockData;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.chunk.PalettedContainerRO;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.bukkit.ChunkSnapshot;

public class CraftChunkSnapshot implements ChunkSnapshot
{
    private final int x;
    private final int z;
    private final int minHeight;
    private final int maxHeight;
    private final int seaLevel;
    private final String worldName;
    private final PalettedContainer<BlockState>[] blockIds;
    private final byte[][] skylight;
    private final byte[][] emitLight;
    private final boolean[] empty;
    private final Heightmap heightmap;
    private final long captureFullTime;
    private final PalettedContainerRO<Holder<Biome>>[] biome;
    
    CraftChunkSnapshot(final int x, final int z, final int minHeight, final int maxHeight, final int seaLevel, final String worldName, final long fullTime, final PalettedContainer<BlockState>[] sectionBlockIDs, final byte[][] sectionSkyLights, final byte[][] sectionEmitLights, final boolean[] sectionEmpty, final Heightmap heightmap, final PalettedContainerRO<Holder<Biome>>[] biome) {
        this.x = x;
        this.z = z;
        this.minHeight = minHeight;
        this.maxHeight = maxHeight;
        this.seaLevel = seaLevel;
        this.worldName = worldName;
        this.captureFullTime = fullTime;
        this.blockIds = sectionBlockIDs;
        this.skylight = sectionSkyLights;
        this.emitLight = sectionEmitLights;
        this.empty = sectionEmpty;
        this.heightmap = heightmap;
        this.biome = biome;
    }
    
    @Override
    public int getX() {
        return this.x;
    }
    
    @Override
    public int getZ() {
        return this.z;
    }
    
    @Override
    public String getWorldName() {
        return this.worldName;
    }
    
    @Override
    public boolean contains(final BlockData block) {
        Preconditions.checkArgument(block != null, (Object)"Block cannot be null");
        final Predicate<BlockState> filter = Predicates.equalTo(((CraftBlockData)block).getState());
        for (final PalettedContainer<BlockState> palette : this.blockIds) {
            if (palette.maybeHas(filter)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public boolean contains(final org.bukkit.block.Biome biome) {
        Preconditions.checkArgument(biome != null, (Object)"Biome cannot be null");
        final Predicate<Holder<Biome>> filter = Predicates.equalTo(CraftBiome.bukkitToMinecraftHolder(biome));
        for (final PalettedContainerRO<Holder<Biome>> palette : this.biome) {
            if (palette.maybeHas(filter)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public Material getBlockType(final int x, final int y, final int z) {
        this.validateChunkCoordinates(x, y, z);
        return this.blockIds[this.getSectionIndex(y)].get(x, y & 0xF, z).getBukkitMaterial();
    }
    
    @Override
    public final BlockData getBlockData(final int x, final int y, final int z) {
        this.validateChunkCoordinates(x, y, z);
        return CraftBlockData.fromData(this.blockIds[this.getSectionIndex(y)].get(x, y & 0xF, z));
    }
    
    @Override
    public final int getData(final int x, final int y, final int z) {
        this.validateChunkCoordinates(x, y, z);
        return CraftMagicNumbers.toLegacyData(this.blockIds[this.getSectionIndex(y)].get(x, y & 0xF, z));
    }
    
    @Override
    public final int getBlockSkyLight(final int x, final int y, final int z) {
        Preconditions.checkState(this.skylight != null, (Object)"ChunkSnapshot created without light data. Please call getSnapshot with includeLightData=true");
        this.validateChunkCoordinates(x, y, z);
        final int off = (y & 0xF) << 7 | z << 3 | x >> 1;
        return this.skylight[this.getSectionIndex(y)][off] >> ((x & 0x1) << 2) & 0xF;
    }
    
    @Override
    public final int getBlockEmittedLight(final int x, final int y, final int z) {
        Preconditions.checkState(this.emitLight != null, (Object)"ChunkSnapshot created without light data. Please call getSnapshot with includeLightData=true");
        this.validateChunkCoordinates(x, y, z);
        final int off = (y & 0xF) << 7 | z << 3 | x >> 1;
        return this.emitLight[this.getSectionIndex(y)][off] >> ((x & 0x1) << 2) & 0xF;
    }
    
    @Override
    public final int getHighestBlockYAt(final int x, final int z) {
        Preconditions.checkState(this.heightmap != null, (Object)"ChunkSnapshot created without height map. Please call getSnapshot with includeMaxblocky=true");
        this.validateChunkCoordinates(x, 0, z);
        return this.heightmap.getHighestTaken(x, z);
    }
    
    @Override
    public final org.bukkit.block.Biome getBiome(final int x, final int z) {
        return this.getBiome(x, 0, z);
    }
    
    @Override
    public final org.bukkit.block.Biome getBiome(final int x, final int y, final int z) {
        Preconditions.checkState(this.biome != null, (Object)"ChunkSnapshot created without biome. Please call getSnapshot with includeBiome=true");
        this.validateChunkCoordinates(x, y, z);
        final PalettedContainerRO<Holder<Biome>> biome = this.biome[this.getSectionIndex(y)];
        return CraftBiome.minecraftHolderToBukkit(biome.get(x >> 2, (y & 0xF) >> 2, z >> 2));
    }
    
    @Override
    public final double getRawBiomeTemperature(final int x, final int z) {
        return this.getRawBiomeTemperature(x, 0, z);
    }
    
    @Override
    public final double getRawBiomeTemperature(final int x, final int y, final int z) {
        Preconditions.checkState(this.biome != null, (Object)"ChunkSnapshot created without biome. Please call getSnapshot with includeBiome=true");
        this.validateChunkCoordinates(x, y, z);
        final PalettedContainerRO<Holder<Biome>> biome = this.biome[this.getSectionIndex(y)];
        return biome.get(x >> 2, (y & 0xF) >> 2, z >> 2).value().getTemperature(new BlockPos(this.x << 4 | x, y, this.z << 4 | z), this.seaLevel);
    }
    
    @Override
    public final long getCaptureFullTime() {
        return this.captureFullTime;
    }
    
    @Override
    public final boolean isSectionEmpty(final int sy) {
        return this.empty[sy];
    }
    
    private int getSectionIndex(final int y) {
        return y - this.minHeight >> 4;
    }
    
    private void validateChunkCoordinates(final int x, final int y, final int z) {
        CraftChunk.validateChunkCoordinates(this.minHeight, this.maxHeight, x, y, z);
    }
}
