// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.generator;

import org.bukkit.craftbukkit.CraftHeightMap;
import org.bukkit.HeightMap;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.material.MaterialData;
import org.bukkit.Material;
import org.bukkit.craftbukkit.block.CraftBiome;
import org.bukkit.block.Biome;
import com.google.common.base.Preconditions;
import org.bukkit.World;
import net.minecraft.world.level.chunk.ChunkAccess;
import java.lang.ref.WeakReference;
import org.bukkit.generator.ChunkGenerator;

public final class CraftChunkData implements ChunkGenerator.ChunkData
{
    private final int maxHeight;
    private final int minHeight;
    private final WeakReference<ChunkAccess> weakChunk;
    
    public CraftChunkData(final World world, final ChunkAccess chunkAccess) {
        this(world.getMaxHeight(), world.getMinHeight(), chunkAccess);
    }
    
    CraftChunkData(final int maxHeight, final int minHeight, final ChunkAccess chunkAccess) {
        this.maxHeight = maxHeight;
        this.minHeight = minHeight;
        this.weakChunk = new WeakReference<ChunkAccess>(chunkAccess);
    }
    
    public ChunkAccess getHandle() {
        final ChunkAccess access = this.weakChunk.get();
        Preconditions.checkState(access != null, (Object)"IChunkAccess no longer present, are you using it in a different tick?");
        return access;
    }
    
    public void breakLink() {
        this.weakChunk.clear();
    }
    
    @Override
    public int getMaxHeight() {
        return this.maxHeight;
    }
    
    @Override
    public int getMinHeight() {
        return this.minHeight;
    }
    
    @Override
    public Biome getBiome(final int x, final int y, final int z) {
        return CraftBiome.minecraftHolderToBukkit(this.getHandle().getNoiseBiome(x >> 2, y >> 2, z >> 2));
    }
    
    @Override
    public void setBlock(final int x, final int y, final int z, final Material material) {
        this.setBlock(x, y, z, material.createBlockData());
    }
    
    @Override
    public void setBlock(final int x, final int y, final int z, final MaterialData material) {
        this.setBlock(x, y, z, CraftMagicNumbers.getBlock(material));
    }
    
    @Override
    public void setBlock(final int x, final int y, final int z, final BlockData blockData) {
        this.setBlock(x, y, z, ((CraftBlockData)blockData).getState());
    }
    
    @Override
    public void setRegion(final int xMin, final int yMin, final int zMin, final int xMax, final int yMax, final int zMax, final Material material) {
        this.setRegion(xMin, yMin, zMin, xMax, yMax, zMax, material.createBlockData());
    }
    
    @Override
    public void setRegion(final int xMin, final int yMin, final int zMin, final int xMax, final int yMax, final int zMax, final MaterialData material) {
        this.setRegion(xMin, yMin, zMin, xMax, yMax, zMax, CraftMagicNumbers.getBlock(material));
    }
    
    @Override
    public void setRegion(final int xMin, final int yMin, final int zMin, final int xMax, final int yMax, final int zMax, final BlockData blockData) {
        this.setRegion(xMin, yMin, zMin, xMax, yMax, zMax, ((CraftBlockData)blockData).getState());
    }
    
    @Override
    public Material getType(final int x, final int y, final int z) {
        return this.getTypeId(x, y, z).getBukkitMaterial();
    }
    
    @Override
    public MaterialData getTypeAndData(final int x, final int y, final int z) {
        return CraftMagicNumbers.getMaterial(this.getTypeId(x, y, z));
    }
    
    @Override
    public BlockData getBlockData(final int x, final int y, final int z) {
        return CraftBlockData.fromData(this.getTypeId(x, y, z));
    }
    
    public void setRegion(int xMin, int yMin, int zMin, int xMax, int yMax, int zMax, final BlockState type) {
        if (xMin > 15 || yMin >= this.maxHeight || zMin > 15) {
            return;
        }
        if (xMin < 0) {
            xMin = 0;
        }
        if (yMin < this.minHeight) {
            yMin = this.minHeight;
        }
        if (zMin < 0) {
            zMin = 0;
        }
        if (xMax > 16) {
            xMax = 16;
        }
        if (yMax > this.maxHeight) {
            yMax = this.maxHeight;
        }
        if (zMax > 16) {
            zMax = 16;
        }
        if (xMin >= xMax || yMin >= yMax || zMin >= zMax) {
            return;
        }
        for (int y = yMin; y < yMax; ++y) {
            for (int x = xMin; x < xMax; ++x) {
                for (int z = zMin; z < zMax; ++z) {
                    this.setBlock(x, y, z, type);
                }
            }
        }
    }
    
    public BlockState getTypeId(final int x, final int y, final int z) {
        if (x != (x & 0xF) || y < this.minHeight || y >= this.maxHeight || z != (z & 0xF)) {
            return Blocks.AIR.defaultBlockState();
        }
        final ChunkAccess access = this.getHandle();
        return access.getBlockState(new BlockPos(access.getPos().getMinBlockX() + x, y, access.getPos().getMinBlockZ() + z));
    }
    
    @Override
    public byte getData(final int x, final int y, final int z) {
        return CraftMagicNumbers.toLegacyData(this.getTypeId(x, y, z));
    }
    
    private void setBlock(final int x, final int y, final int z, final BlockState type) {
        if (x != (x & 0xF) || y < this.minHeight || y >= this.maxHeight || z != (z & 0xF)) {
            return;
        }
        final ChunkAccess access = this.getHandle();
        final BlockPos pos = new BlockPos(access.getPos().getMinBlockX() + x, y, access.getPos().getMinBlockZ() + z);
        final BlockState oldBlockState = access.setBlockState(pos, type);
        if (type.hasBlockEntity()) {
            final BlockEntity blockEntity = ((EntityBlock)type.getBlock()).newBlockEntity(pos, type);
            if (blockEntity == null) {
                access.removeBlockEntity(pos);
            }
            else {
                access.setBlockEntity(blockEntity);
            }
        }
        else if (oldBlockState != null && oldBlockState.hasBlockEntity()) {
            access.removeBlockEntity(pos);
        }
    }
    
    @Override
    public int getHeight(final HeightMap heightMap, final int x, final int z) {
        Preconditions.checkArgument(heightMap != null, (Object)"HeightMap cannot be null");
        Preconditions.checkArgument(x >= 0 && x <= 15 && z >= 0 && z <= 15, "Cannot get height outside of a chunks bounds, must be between 0 and 15, got x: %s, z: %s", x, z);
        return this.getHandle().getHeight(CraftHeightMap.toNMS(heightMap), x, z);
    }
}
