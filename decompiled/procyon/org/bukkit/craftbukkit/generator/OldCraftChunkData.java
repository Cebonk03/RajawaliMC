// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.generator;

import org.bukkit.HeightMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import io.papermc.paper.FeatureHooks;
import org.bukkit.craftbukkit.CraftWorld;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.craftbukkit.block.CraftBlockType;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.material.MaterialData;
import org.bukkit.Material;
import org.bukkit.block.Biome;
import java.util.HashSet;
import org.bukkit.World;
import net.minecraft.core.BlockPos;
import java.util.Set;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.LevelChunkSection;
import org.bukkit.generator.ChunkGenerator;

@Deprecated
public final class OldCraftChunkData implements ChunkGenerator.ChunkData
{
    private final int minHeight;
    private final int maxHeight;
    private final LevelChunkSection[] sections;
    private final PalettedContainerFactory palettedContainerFactory;
    private Set<BlockPos> tiles;
    private final Set<BlockPos> lights;
    private final World world;
    
    public OldCraftChunkData(final int minHeight, final int maxHeight, final PalettedContainerFactory palettedContainerFactory) {
        this(minHeight, maxHeight, palettedContainerFactory, null);
    }
    
    public OldCraftChunkData(final int minHeight, final int maxHeight, final PalettedContainerFactory palettedContainerFactory, final World world) {
        this.lights = new HashSet<BlockPos>();
        this.world = world;
        this.minHeight = minHeight;
        this.maxHeight = maxHeight;
        this.palettedContainerFactory = palettedContainerFactory;
        this.sections = new LevelChunkSection[(maxHeight - 1 >> 4) + 1 - (minHeight >> 4)];
    }
    
    @Override
    public int getMinHeight() {
        return this.minHeight;
    }
    
    @Override
    public int getMaxHeight() {
        return this.maxHeight;
    }
    
    @Override
    public Biome getBiome(final int x, final int y, final int z) {
        throw new UnsupportedOperationException("Unsupported, in older chunk generator api");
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
        return CraftBlockType.minecraftToBukkit(this.getTypeId(x, y, z).getBlock());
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
            final LevelChunkSection section = this.getChunkSection(y, true);
            final int offsetBase = y & 0xF;
            for (int x = xMin; x < xMax; ++x) {
                for (int z = zMin; z < zMax; ++z) {
                    section.setBlockState(x, offsetBase, z, type);
                }
            }
        }
    }
    
    public BlockState getTypeId(final int x, final int y, final int z) {
        if (x != (x & 0xF) || y < this.minHeight || y >= this.maxHeight || z != (z & 0xF)) {
            return Blocks.AIR.defaultBlockState();
        }
        final LevelChunkSection section = this.getChunkSection(y, false);
        if (section == null) {
            return Blocks.AIR.defaultBlockState();
        }
        return section.getBlockState(x, y & 0xF, z);
    }
    
    @Override
    public byte getData(final int x, final int y, final int z) {
        return CraftMagicNumbers.toLegacyData(this.getTypeId(x, y, z));
    }
    
    private void setBlock(final int x, final int y, final int z, final BlockState type) {
        if (x != (x & 0xF) || y < this.minHeight || y >= this.maxHeight || z != (z & 0xF)) {
            return;
        }
        final LevelChunkSection section = this.getChunkSection(y, true);
        section.setBlockState(x, y & 0xF, z, type);
        if (type.getLightEmission() > 0) {
            this.lights.add(new BlockPos(x, y, z));
        }
        else {
            this.lights.remove(new BlockPos(x, y, z));
        }
        if (type.hasBlockEntity()) {
            if (this.tiles == null) {
                this.tiles = new HashSet<BlockPos>();
            }
            this.tiles.add(new BlockPos(x, y, z));
        }
    }
    
    private LevelChunkSection getChunkSection(final int y, final boolean create) {
        final int offset = y - this.minHeight >> 4;
        LevelChunkSection section = this.sections[offset];
        if (create && section == null) {
            section = (this.sections[offset] = FeatureHooks.createSection(this.palettedContainerFactory, (this.world instanceof CraftWorld) ? ((CraftWorld)this.world).getHandle() : null, null, offset + (this.minHeight >> 4)));
        }
        return section;
    }
    
    LevelChunkSection[] getRawChunkData() {
        return this.sections;
    }
    
    Set<BlockPos> getTiles() {
        return this.tiles;
    }
    
    Set<BlockPos> getLights() {
        return this.lights;
    }
    
    @Override
    public int getHeight(final HeightMap heightMap, final int x, final int z) {
        throw new UnsupportedOperationException("Unsupported, in older chunk generator api");
    }
}
