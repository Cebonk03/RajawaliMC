/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level;

import com.google.common.base.Suppliers;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.EmptyLevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public class PathNavigationRegion
implements CollisionGetter {
    protected final int centerX;
    protected final int centerZ;
    protected final Level level;
    private final Supplier<Holder<Biome>> plains;
    private static final BlockState DEFAULT_BLOCK = Blocks.AIR.defaultBlockState();
    private static final FluidState DEFAULT_FLUID = Fluids.EMPTY.defaultFluidState();
    private ChunkAccess[] chunksFlat;
    private int xLen;
    private int zLen;
    private final int minSectionY;
    private final int minY;
    private final int maxY;
    private final int height;
    private static transient /* synthetic */ String NTSacPDuWo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PathNavigationRegion(Level level, BlockPos centerPos, BlockPos offsetPos) {
        this.level = level;
        this.plains = Suppliers.memoize(() -> level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.PLAINS));
        int centerSectionX = SectionPos.blockToSectionCoord(centerPos.getX());
        int centerSectionZ = SectionPos.blockToSectionCoord(centerPos.getZ());
        int offsetSectionX = SectionPos.blockToSectionCoord(offsetPos.getX());
        int offsetSectionZ = SectionPos.blockToSectionCoord(offsetPos.getZ());
        this.centerX = centerSectionX;
        this.centerZ = centerSectionZ;
        this.xLen = 1 + offsetSectionX - centerSectionX;
        this.zLen = 1 + offsetSectionZ - centerSectionZ;
        this.chunksFlat = new ChunkAccess[this.xLen * this.zLen];
        ChunkSource chunkSource = level.getChunkSource();
        this.minY = this.level.getMinY();
        this.maxY = this.level.getMaxY();
        this.minSectionY = this.level.getMinSectionY();
        this.height = this.level.getHeight();
        for (int secX = centerSectionX; secX <= offsetSectionX; ++secX) {
            for (int secZ = centerSectionZ; secZ <= offsetSectionZ; ++secZ) {
                int xIndex = secX - centerSectionX;
                int zIndex = secZ - centerSectionZ;
                this.chunksFlat[xIndex * this.zLen + zIndex] = chunkSource.getChunkNow(secX, secZ);
            }
        }
    }

    private ChunkAccess getChunk(BlockPos pos) {
        return this.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    private ChunkAccess getChunk(int x, int z) {
        ChunkAccess chunk;
        int dx = x - this.centerX;
        int dz = z - this.centerZ;
        if (dx >= 0 && dx < this.xLen && dz >= 0 && dz < this.zLen && (chunk = this.chunksFlat[dx * this.zLen + dz]) != null) {
            return chunk;
        }
        return new EmptyLevelChunk(this.level, new ChunkPos(x, z), this.plains.get());
    }

    private @Nullable ChunkAccess getChunkIfLoaded(int x, int z) {
        int dx = x - this.centerX;
        int dz = z - this.centerZ;
        if (dx >= 0 && dx < this.xLen && dz >= 0 && dz < this.zLen) {
            return this.chunksFlat[dx * this.zLen + dz];
        }
        return null;
    }

    @Override
    public final @Nullable FluidState getFluidIfLoaded(BlockPos pos) {
        ChunkAccess chunk = this.getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4);
        return chunk == null ? null : chunk.getFluidState(pos);
    }

    @Override
    public final @Nullable BlockState getBlockStateIfLoaded(BlockPos pos) {
        ChunkAccess chunk = this.getChunkIfLoaded(pos.getX() >> 4, pos.getZ() >> 4);
        return chunk == null ? null : chunk.getBlockState(pos);
    }

    @Override
    public WorldBorder getWorldBorder() {
        return this.level.getWorldBorder();
    }

    @Override
    public BlockGetter getChunkForCollisions(int chunkX, int chunkZ) {
        return this.getChunk(chunkX, chunkZ);
    }

    @Override
    public List<VoxelShape> getEntityCollisions(@Nullable Entity entity, AABB collisionBox) {
        return List.of();
    }

    @Override
    public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
        return this.getChunk(pos).getBlockEntity(pos);
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        int y = pos.getY();
        if (y >= this.minY && y <= this.maxY) {
            LevelChunkSection section;
            ChunkAccess chunk;
            int x = pos.getX();
            int z = pos.getZ();
            int chunkX = SectionPos.blockToSectionCoord(x) - this.centerX;
            int chunkZ = SectionPos.blockToSectionCoord(z) - this.centerZ;
            if (chunkX >= 0 && chunkX < this.xLen && chunkZ >= 0 && chunkZ < this.zLen && (chunk = this.chunksFlat[chunkX * this.zLen + chunkZ]) != null && (section = chunk.sections[(y >> 4) - this.minSectionY]) != null) {
                return section.getBlockState(x & 0xF, y & 0xF, z & 0xF);
            }
        }
        return DEFAULT_BLOCK;
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        int y = pos.getY();
        if (y >= this.minY && y <= this.maxY) {
            LevelChunkSection section;
            ChunkAccess chunk;
            int x = pos.getX();
            int z = pos.getZ();
            int chunkX = SectionPos.blockToSectionCoord(x) - this.centerX;
            int chunkZ = SectionPos.blockToSectionCoord(z) - this.centerZ;
            if (chunkX >= 0 && chunkX < this.xLen && chunkZ >= 0 && chunkZ < this.zLen && (chunk = this.chunksFlat[chunkX * this.zLen + chunkZ]) != null && (section = chunk.sections[(y >> 4) - this.minSectionY]) != null) {
                return section.getFluidState(x & 0xF, y & 0xF, z & 0xF);
            }
        }
        return DEFAULT_FLUID;
    }

    @Override
    public int getMinY() {
        return this.minY;
    }

    @Override
    public int getHeight() {
        return this.height;
    }
}

