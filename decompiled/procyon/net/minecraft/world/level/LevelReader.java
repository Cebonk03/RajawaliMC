// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level;

import net.minecraft.world.attribute.EnvironmentAttributeReader;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.core.QuartPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import java.util.stream.Stream;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.biome.BiomeManager;
import ca.spottedleaf.moonrise.patches.chunk_system.level.ChunkSystemLevelReader;

public interface LevelReader extends ChunkSystemLevelReader, BlockAndTintGetter, CollisionGetter, SignalGetter, BiomeManager.NoiseBiomeSource
{
    default ChunkAccess moonrise$syncLoadNonFull(final int chunkX, final int chunkZ, final ChunkStatus status) {
        if (status == null || status.isOrAfter(ChunkStatus.FULL)) {
            throw new IllegalArgumentException("Status: " + status.toString());
        }
        return this.getChunk(chunkX, chunkZ, status, true);
    }
    
    ChunkAccess getChunk(final int p0, final int p1, final ChunkStatus p2, final boolean p3);
    
    ChunkAccess getChunkIfLoadedImmediately(final int p0, final int p1);
    
    default ChunkAccess getChunkIfLoadedImmediately(final BlockPos pos) {
        return this.getChunkIfLoadedImmediately(pos.getX() >> 4, pos.getZ() >> 4);
    }
    
    @Deprecated
    boolean hasChunk(final int p0, final int p1);
    
    int getHeight(final Heightmap.Types p0, final int p1, final int p2);
    
    default int getHeight(final Heightmap.Types heightmapType, final BlockPos pos) {
        return this.getHeight(heightmapType, pos.getX(), pos.getZ());
    }
    
    int getSkyDarken();
    
    BiomeManager getBiomeManager();
    
    default Holder<Biome> getBiome(final BlockPos pos) {
        return this.getBiomeManager().getBiome(pos);
    }
    
    default Stream<BlockState> getBlockStatesIfLoaded(final AABB aabb) {
        final int floor = Mth.floor(aabb.minX);
        final int floor2 = Mth.floor(aabb.maxX);
        final int floor3 = Mth.floor(aabb.minY);
        final int floor4 = Mth.floor(aabb.maxY);
        final int floor5 = Mth.floor(aabb.minZ);
        final int floor6 = Mth.floor(aabb.maxZ);
        return this.hasChunksAt(floor, floor3, floor5, floor2, floor4, floor6) ? this.getBlockStates(aabb) : Stream.empty();
    }
    
    default int getBlockTint(final BlockPos pos, final ColorResolver colorResolver) {
        return colorResolver.getColor(this.getBiome(pos).value(), pos.getX(), pos.getZ());
    }
    
    default Holder<Biome> getNoiseBiome(final int x, final int y, final int z) {
        final ChunkAccess chunk = this.getChunk(QuartPos.toSection(x), QuartPos.toSection(z), ChunkStatus.BIOMES, false);
        return (chunk != null) ? chunk.getNoiseBiome(x, y, z) : this.getUncachedNoiseBiome(x, y, z);
    }
    
    Holder<Biome> getUncachedNoiseBiome(final int p0, final int p1, final int p2);
    
    boolean isClientSide();
    
    int getSeaLevel();
    
    DimensionType dimensionType();
    
    default int getMinY() {
        return this.dimensionType().minY();
    }
    
    default int getHeight() {
        return this.dimensionType().height();
    }
    
    default BlockPos getHeightmapPos(final Heightmap.Types heightmapType, final BlockPos pos) {
        return new BlockPos(pos.getX(), this.getHeight(heightmapType, pos.getX(), pos.getZ()), pos.getZ());
    }
    
    default boolean isEmptyBlock(final BlockPos pos) {
        return this.getBlockState(pos).isAir();
    }
    
    default boolean canSeeSkyFromBelowWater(final BlockPos pos) {
        if (pos.getY() >= this.getSeaLevel()) {
            return this.canSeeSky(pos);
        }
        final BlockPos blockPos = new BlockPos(pos.getX(), this.getSeaLevel(), pos.getZ());
        if (!this.canSeeSky(blockPos)) {
            return false;
        }
        for (BlockPos var4 = blockPos.below(); var4.getY() > pos.getY(); var4 = var4.below()) {
            final BlockState blockState = this.getBlockState(var4);
            if (blockState.getLightBlock() > 0 && !blockState.liquid()) {
                return false;
            }
        }
        return true;
    }
    
    default float getPathfindingCostFromLightLevels(final BlockPos pos) {
        return this.getLightLevelDependentMagicValue(pos) - 0.5f;
    }
    
    @Deprecated
    default float getLightLevelDependentMagicValue(final BlockPos pos) {
        final float f = this.getMaxLocalRawBrightness(pos) / 15.0f;
        final float f2 = f / (4.0f - 3.0f * f);
        return Mth.lerp(this.dimensionType().ambientLight(), f2, 1.0f);
    }
    
    default ChunkAccess getChunk(final BlockPos pos) {
        return this.getChunk(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }
    
    default ChunkAccess getChunk(final int chunkX, final int chunkZ) {
        return this.getChunk(chunkX, chunkZ, ChunkStatus.FULL, true);
    }
    
    default ChunkAccess getChunk(final int chunkX, final int chunkZ, final ChunkStatus chunkStatus) {
        return this.getChunk(chunkX, chunkZ, chunkStatus, true);
    }
    
    default BlockGetter getChunkForCollisions(final int chunkX, final int chunkZ) {
        return this.getChunk(chunkX, chunkZ, ChunkStatus.EMPTY, false);
    }
    
    default boolean isWaterAt(final BlockPos pos) {
        return this.getFluidState(pos).is(FluidTags.WATER);
    }
    
    default boolean containsAnyLiquid(final AABB aabb) {
        final int floor = Mth.floor(aabb.minX);
        final int ceil = Mth.ceil(aabb.maxX);
        final int floor2 = Mth.floor(aabb.minY);
        final int ceil2 = Mth.ceil(aabb.maxY);
        final int floor3 = Mth.floor(aabb.minZ);
        final int ceil3 = Mth.ceil(aabb.maxZ);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i = floor; i < ceil; ++i) {
            for (int i2 = floor2; i2 < ceil2; ++i2) {
                for (int i3 = floor3; i3 < ceil3; ++i3) {
                    final BlockState blockState = this.getBlockState(mutableBlockPos.set(i, i2, i3));
                    if (!blockState.getFluidState().isEmpty()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    default int getMaxLocalRawBrightness(final BlockPos pos) {
        return this.getMaxLocalRawBrightness(pos, this.getSkyDarken());
    }
    
    default int getMaxLocalRawBrightness(final BlockPos pos, final int amount) {
        return (pos.getX() >= -30000000 && pos.getZ() >= -30000000 && pos.getX() < 30000000 && pos.getZ() < 30000000) ? this.getRawBrightness(pos, amount) : 15;
    }
    
    @Deprecated
    default boolean hasChunkAt(final int x, final int z) {
        return this.hasChunk(SectionPos.blockToSectionCoord(x), SectionPos.blockToSectionCoord(z));
    }
    
    @Deprecated
    default boolean hasChunkAt(final BlockPos pos) {
        return this.hasChunkAt(pos.getX(), pos.getZ());
    }
    
    @Deprecated
    default boolean hasChunksAt(final BlockPos from, final BlockPos to) {
        return this.hasChunksAt(from.getX(), from.getY(), from.getZ(), to.getX(), to.getY(), to.getZ());
    }
    
    @Deprecated
    default boolean hasChunksAt(final int fromX, final int fromY, final int fromZ, final int toX, final int toY, final int toZ) {
        return toY >= this.getMinY() && fromY <= this.getMaxY() && this.hasChunksAt(fromX, fromZ, toX, toZ);
    }
    
    @Deprecated
    default boolean hasChunksAt(final int fromX, final int fromZ, final int toX, final int toZ) {
        final int sectionPosCoord = SectionPos.blockToSectionCoord(fromX);
        final int sectionPosCoord2 = SectionPos.blockToSectionCoord(toX);
        final int sectionPosCoord3 = SectionPos.blockToSectionCoord(fromZ);
        final int sectionPosCoord4 = SectionPos.blockToSectionCoord(toZ);
        for (int i = sectionPosCoord; i <= sectionPosCoord2; ++i) {
            for (int i2 = sectionPosCoord3; i2 <= sectionPosCoord4; ++i2) {
                if (!this.hasChunk(i, i2)) {
                    return false;
                }
            }
        }
        return true;
    }
    
    RegistryAccess registryAccess();
    
    FeatureFlagSet enabledFeatures();
    
    default <T> HolderLookup<T> holderLookup(final ResourceKey<? extends Registry<? extends T>> registryKey) {
        final Registry<T> registry = this.registryAccess().lookupOrThrow(registryKey);
        return (HolderLookup<T>)registry.filterFeatures(this.enabledFeatures());
    }
    
    EnvironmentAttributeReader environmentAttributes();
}
