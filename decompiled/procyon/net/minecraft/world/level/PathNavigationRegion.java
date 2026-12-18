// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.List;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.core.SectionPos;
import com.google.common.base.Suppliers;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import java.util.function.Supplier;

public class PathNavigationRegion implements CollisionGetter
{
    protected final int centerX;
    protected final int centerZ;
    protected final Level level;
    private final Supplier<Holder<Biome>> plains;
    private static final BlockState DEFAULT_BLOCK;
    private static final FluidState DEFAULT_FLUID;
    private ChunkAccess[] chunksFlat;
    private int xLen;
    private int zLen;
    private final int minSectionY;
    private final int minY;
    private final int maxY;
    private final int height;
    
    public PathNavigationRegion(final Level level, final BlockPos centerPos, final BlockPos offsetPos) {
        this.level = level;
        this.plains = (Supplier<Holder<Biome>>)Suppliers.memoize(() -> level.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<?>>)Registries.BIOME).getOrThrow(Biomes.PLAINS));
        final int centerSectionX = SectionPos.blockToSectionCoord(centerPos.getX());
        final int centerSectionZ = SectionPos.blockToSectionCoord(centerPos.getZ());
        final int offsetSectionX = SectionPos.blockToSectionCoord(offsetPos.getX());
        final int offsetSectionZ = SectionPos.blockToSectionCoord(offsetPos.getZ());
        this.centerX = centerSectionX;
        this.centerZ = centerSectionZ;
        this.xLen = 1 + offsetSectionX - centerSectionX;
        this.zLen = 1 + offsetSectionZ - centerSectionZ;
        this.chunksFlat = new ChunkAccess[this.xLen * this.zLen];
        final ChunkSource chunkSource = level.getChunkSource();
        this.minY = this.level.getMinY();
        this.maxY = this.level.getMaxY();
        this.minSectionY = this.level.getMinSectionY();
        this.height = this.level.getHeight();
        for (int secX = centerSectionX; secX <= offsetSectionX; ++secX) {
            for (int secZ = centerSectionZ; secZ <= offsetSectionZ; ++secZ) {
                final int xIndex = secX - centerSectionX;
                final int zIndex = secZ - centerSectionZ;
                this.chunksFlat[xIndex * this.zLen + zIndex] = chunkSource.getChunkNow(secX, secZ);
            }
        }
    }
    
    private ChunkAccess getChunk(final BlockPos pos) {
        return this.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }
    
    private ChunkAccess getChunk(final int x, final int z) {
        final int dx = x - this.centerX;
        final int dz = z - this.centerZ;
        if (dx >= 0 && dx < this.xLen && dz >= 0 && dz < this.zLen) {
            final ChunkAccess chunk = this.chunksFlat[dx * this.zLen + dz];
            if (chunk != null) {
                return chunk;
            }
        }
        return new EmptyLevelChunk(this.level, new ChunkPos(x, z), this.plains.get());
    }
    
    private ChunkAccess getChunkIfLoaded(final int x, final int z) {
        final int dx = x - this.centerX;
        final int dz = z - this.centerZ;
        if (dx >= 0 && dx < this.xLen && dz >= 0 && dz < this.zLen) {
            return this.chunksFlat[dx * this.zLen + dz];
        }
        return null;
    }
    
    @Override
    public final FluidState getFluidIfLoaded(final BlockPos pos) {
        final ChunkAccess chunk = this.getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4);
        return (chunk == null) ? null : chunk.getFluidState(pos);
    }
    
    @Override
    public final BlockState getBlockStateIfLoaded(final BlockPos pos) {
        final ChunkAccess chunk = this.getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4);
        return (chunk == null) ? null : chunk.getBlockState(pos);
    }
    
    @Override
    public WorldBorder getWorldBorder() {
        return this.level.getWorldBorder();
    }
    
    @Override
    public BlockGetter getChunkForCollisions(final int chunkX, final int chunkZ) {
        return this.getChunk(chunkX, chunkZ);
    }
    
    @Override
    public List<VoxelShape> getEntityCollisions(final Entity entity, final AABB collisionBox) {
        return List.of();
    }
    
    @Override
    public BlockEntity getBlockEntity(final BlockPos pos) {
        return this.getChunk(pos).getBlockEntity(pos);
    }
    
    @Override
    public BlockState getBlockState(final BlockPos pos) {
        final int y = pos.getY();
        if (y >= this.minY && y <= this.maxY) {
            final int x = pos.getX();
            final int z = pos.getZ();
            final int chunkX = SectionPos.blockToSectionCoord(x) - this.centerX;
            final int chunkZ = SectionPos.blockToSectionCoord(z) - this.centerZ;
            if (chunkX >= 0 && chunkX < this.xLen && chunkZ >= 0 && chunkZ < this.zLen) {
                final ChunkAccess chunk = this.chunksFlat[chunkX * this.zLen + chunkZ];
                if (chunk != null) {
                    final LevelChunkSection section = chunk.sections[(y >> 4) - this.minSectionY];
                    if (section != null) {
                        return section.getBlockState(x & 0xF, y & 0xF, z & 0xF);
                    }
                }
            }
        }
        return PathNavigationRegion.DEFAULT_BLOCK;
    }
    
    @Override
    public FluidState getFluidState(final BlockPos pos) {
        final int y = pos.getY();
        if (y >= this.minY && y <= this.maxY) {
            final int x = pos.getX();
            final int z = pos.getZ();
            final int chunkX = SectionPos.blockToSectionCoord(x) - this.centerX;
            final int chunkZ = SectionPos.blockToSectionCoord(z) - this.centerZ;
            if (chunkX >= 0 && chunkX < this.xLen && chunkZ >= 0 && chunkZ < this.zLen) {
                final ChunkAccess chunk = this.chunksFlat[chunkX * this.zLen + chunkZ];
                if (chunk != null) {
                    final LevelChunkSection section = chunk.sections[(y >> 4) - this.minSectionY];
                    if (section != null) {
                        return section.getFluidState(x & 0xF, y & 0xF, z & 0xF);
                    }
                }
            }
        }
        return PathNavigationRegion.DEFAULT_FLUID;
    }
    
    @Override
    public int getMinY() {
        return this.minY;
    }
    
    @Override
    public int getHeight() {
        return this.height;
    }
    
    static {
        DEFAULT_BLOCK = Blocks.AIR.defaultBlockState();
        DEFAULT_FLUID = Fluids.EMPTY.defaultFluidState();
    }
}
