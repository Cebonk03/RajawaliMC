// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.world.level.block.Blocks;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.level.biome.Biomes;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.stream.Stream;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.util.Mth;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.LevelHeightAccessor;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.StructureManager;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.FixedBiomeSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.chunk.ChunkGenerator;

public class DebugLevelSource extends ChunkGenerator
{
    public static final MapCodec<DebugLevelSource> CODEC;
    private static final int BLOCK_MARGIN = 2;
    private static final List<BlockState> ALL_BLOCKS;
    private static final int GRID_WIDTH;
    private static final int GRID_HEIGHT;
    protected static final BlockState AIR;
    protected static final BlockState BARRIER;
    public static final int HEIGHT = 70;
    public static final int BARRIER_HEIGHT = 60;
    
    public DebugLevelSource(final Holder.Reference<Biome> biomeSource) {
        super(new FixedBiomeSource(biomeSource));
    }
    
    @Override
    protected MapCodec<? extends ChunkGenerator> codec() {
        return DebugLevelSource.CODEC;
    }
    
    @Override
    public void buildSurface(final WorldGenRegion region, final StructureManager structureManager, final RandomState random, final ChunkAccess chunk) {
    }
    
    @Override
    public void applyBiomeDecoration(final WorldGenLevel level, final ChunkAccess chunk, final StructureManager structureManager) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final ChunkPos pos = chunk.getPos();
        final int i = pos.x;
        final int i2 = pos.z;
        for (int i3 = 0; i3 < 16; ++i3) {
            for (int i4 = 0; i4 < 16; ++i4) {
                final int blockPosCoord = SectionPos.sectionToBlockCoord(i, i3);
                final int blockPosCoord2 = SectionPos.sectionToBlockCoord(i2, i4);
                level.setBlock(mutableBlockPos.set(blockPosCoord, 60, blockPosCoord2), DebugLevelSource.BARRIER, 2);
                final BlockState blockStateFor = getBlockStateFor(blockPosCoord, blockPosCoord2);
                level.setBlock(mutableBlockPos.set(blockPosCoord, 70, blockPosCoord2), blockStateFor, 2);
            }
        }
    }
    
    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(final Blender blender, final RandomState randomState, final StructureManager structureManager, final ChunkAccess chunk) {
        return CompletableFuture.completedFuture(chunk);
    }
    
    @Override
    public int getBaseHeight(final int x, final int z, final Heightmap.Types type, final LevelHeightAccessor level, final RandomState random) {
        return 0;
    }
    
    @Override
    public NoiseColumn getBaseColumn(final int x, final int z, final LevelHeightAccessor height, final RandomState random) {
        return new NoiseColumn(0, new BlockState[0]);
    }
    
    @Override
    public void addDebugScreenInfo(final List<String> info, final RandomState random, final BlockPos pos) {
    }
    
    public static BlockState getBlockStateFor(int chunkX, int chunkZ) {
        BlockState blockState = DebugLevelSource.AIR;
        if (chunkX > 0 && chunkZ > 0 && chunkX % 2 != 0 && chunkZ % 2 != 0) {
            chunkX /= 2;
            chunkZ /= 2;
            if (chunkX <= DebugLevelSource.GRID_WIDTH && chunkZ <= DebugLevelSource.GRID_HEIGHT) {
                final int abs = Mth.abs(chunkX * DebugLevelSource.GRID_WIDTH + chunkZ);
                if (abs < DebugLevelSource.ALL_BLOCKS.size()) {
                    blockState = DebugLevelSource.ALL_BLOCKS.get(abs);
                }
            }
        }
        return blockState;
    }
    
    @Override
    public void applyCarvers(final WorldGenRegion region, final long seed, final RandomState random, final BiomeManager biomeManager, final StructureManager structureManager, final ChunkAccess chunk) {
    }
    
    @Override
    public void spawnOriginalMobs(final WorldGenRegion region) {
    }
    
    @Override
    public int getMinY() {
        return 0;
    }
    
    @Override
    public int getGenDepth() {
        return 384;
    }
    
    @Override
    public int getSeaLevel() {
        return 63;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(RegistryOps.retrieveElement(Biomes.PLAINS)).apply(instance, instance.stable(DebugLevelSource::new)));
        ALL_BLOCKS = StreamSupport.stream(BuiltInRegistries.BLOCK.spliterator(), false).flatMap(block -> block.getStateDefinition().getPossibleStates().stream()).collect((Collector<? super Object, ?, List<BlockState>>)Collectors.toList());
        GRID_WIDTH = Mth.ceil(Mth.sqrt((float)DebugLevelSource.ALL_BLOCKS.size()));
        GRID_HEIGHT = Mth.ceil(DebugLevelSource.ALL_BLOCKS.size() / (float)DebugLevelSource.GRID_WIDTH);
        AIR = Blocks.AIR.defaultBlockState();
        BARRIER = Blocks.BARRIER.defaultBlockState();
    }
}
