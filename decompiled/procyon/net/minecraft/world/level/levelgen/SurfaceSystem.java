// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import java.util.Arrays;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biomes;
import java.util.Objects;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.BlockColumn;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Registry;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.block.state.BlockState;

public class SurfaceSystem
{
    private static final BlockState WHITE_TERRACOTTA;
    private static final BlockState ORANGE_TERRACOTTA;
    private static final BlockState TERRACOTTA;
    private static final BlockState YELLOW_TERRACOTTA;
    private static final BlockState BROWN_TERRACOTTA;
    private static final BlockState RED_TERRACOTTA;
    private static final BlockState LIGHT_GRAY_TERRACOTTA;
    private static final BlockState PACKED_ICE;
    private static final BlockState SNOW_BLOCK;
    private final BlockState defaultBlock;
    private final int seaLevel;
    private final BlockState[] clayBands;
    private final NormalNoise clayBandsOffsetNoise;
    private final NormalNoise badlandsPillarNoise;
    private final NormalNoise badlandsPillarRoofNoise;
    private final NormalNoise badlandsSurfaceNoise;
    private final NormalNoise icebergPillarNoise;
    private final NormalNoise icebergPillarRoofNoise;
    private final NormalNoise icebergSurfaceNoise;
    private final PositionalRandomFactory noiseRandom;
    private final NormalNoise surfaceNoise;
    private final NormalNoise surfaceSecondaryNoise;
    
    public SurfaceSystem(final RandomState randomState, final BlockState defaultBlock, final int seaLevel, final PositionalRandomFactory noiseRandom) {
        this.defaultBlock = defaultBlock;
        this.seaLevel = seaLevel;
        this.noiseRandom = noiseRandom;
        this.clayBandsOffsetNoise = randomState.getOrCreateNoise(Noises.CLAY_BANDS_OFFSET);
        this.clayBands = generateBands(noiseRandom.fromHashOf(Identifier.withDefaultNamespace("clay_bands")));
        this.surfaceNoise = randomState.getOrCreateNoise(Noises.SURFACE);
        this.surfaceSecondaryNoise = randomState.getOrCreateNoise(Noises.SURFACE_SECONDARY);
        this.badlandsPillarNoise = randomState.getOrCreateNoise(Noises.BADLANDS_PILLAR);
        this.badlandsPillarRoofNoise = randomState.getOrCreateNoise(Noises.BADLANDS_PILLAR_ROOF);
        this.badlandsSurfaceNoise = randomState.getOrCreateNoise(Noises.BADLANDS_SURFACE);
        this.icebergPillarNoise = randomState.getOrCreateNoise(Noises.ICEBERG_PILLAR);
        this.icebergPillarRoofNoise = randomState.getOrCreateNoise(Noises.ICEBERG_PILLAR_ROOF);
        this.icebergSurfaceNoise = randomState.getOrCreateNoise(Noises.ICEBERG_SURFACE);
    }
    
    public void buildSurface(final RandomState randomState, final BiomeManager biomeManager, final Registry<Biome> biomes, final boolean useLegacyRandomSource, final WorldGenerationContext context, final ChunkAccess chunk, final NoiseChunk noiseChunk, final SurfaceRules.RuleSource ruleSource) {
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        final ChunkPos pos = chunk.getPos();
        final int minBlockX = pos.getMinBlockX();
        final int minBlockZ = pos.getMinBlockZ();
        final BlockColumn blockColumn = new BlockColumn(this) {
            @Override
            public BlockState getBlock(final int pos1) {
                return chunk.getBlockState(mutableBlockPos.setY(pos1));
            }
            
            @Override
            public void setBlock(final int pos1, final BlockState state) {
                final LevelHeightAccessor heightAccessorForGeneration = chunk.getHeightAccessorForGeneration();
                if (heightAccessorForGeneration.isInsideBuildHeight(pos1)) {
                    chunk.setBlockState(mutableBlockPos.setY(pos1), state);
                    if (!state.getFluidState().isEmpty()) {
                        chunk.markPosForPostprocessing(mutableBlockPos);
                    }
                }
            }
            
            @Override
            public String toString() {
                return "ChunkBlockColumn " + String.valueOf(pos);
            }
        };
        Objects.requireNonNull(biomeManager);
        final SurfaceRules.Context context2 = new SurfaceRules.Context(this, randomState, chunk, noiseChunk, biomeManager::getBiome, biomes, context);
        final SurfaceRules.SurfaceRule surfaceRule = ruleSource.apply(context2);
        final BlockPos.MutableBlockPos mutableBlockPos2 = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 16; ++i) {
            for (int i2 = 0; i2 < 16; ++i2) {
                final int i3 = minBlockX + i;
                final int i4 = minBlockZ + i2;
                final int i5 = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, i, i2) + 1;
                mutableBlockPos.setX(i3).setZ(i4);
                final Holder<Biome> biome = biomeManager.getBiome(mutableBlockPos2.set(i3, useLegacyRandomSource ? 0 : i5, i4));
                if (biome.is(Biomes.ERODED_BADLANDS)) {
                    this.erodedBadlandsExtension(blockColumn, i3, i4, i5, chunk);
                }
                final int i6 = chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, i, i2) + 1;
                context2.updateXZ(i3, i4);
                int i7 = 0;
                int i8 = Integer.MIN_VALUE;
                int i9 = Integer.MAX_VALUE;
                for (int minY = chunk.getMinY(), i10 = i6; i10 >= minY; --i10) {
                    final BlockState block = blockColumn.getBlock(i10);
                    if (block.isAir()) {
                        i7 = 0;
                        i8 = Integer.MIN_VALUE;
                    }
                    else if (!block.getFluidState().isEmpty()) {
                        if (i8 == Integer.MIN_VALUE) {
                            i8 = i10 + 1;
                        }
                    }
                    else {
                        if (i9 >= i10) {
                            i9 = -32512;
                            for (int i11 = i10 - 1; i11 >= minY - 1; --i11) {
                                final BlockState block2 = blockColumn.getBlock(i11);
                                if (!this.isStone(block2)) {
                                    i9 = i11 + 1;
                                    break;
                                }
                            }
                        }
                        ++i7;
                        final int i10x = i10 - i9 + 1;
                        context2.updateY(i7, i10x, i8, i3, i10, i4);
                        if (block == this.defaultBlock) {
                            final BlockState block2 = surfaceRule.tryApply(i3, i10, i4);
                            if (block2 != null) {
                                blockColumn.setBlock(i10, block2);
                            }
                        }
                    }
                }
                if (biome.is(Biomes.FROZEN_OCEAN) || biome.is(Biomes.DEEP_FROZEN_OCEAN)) {
                    this.frozenOceanExtension(context2.getMinSurfaceLevel(), biome.value(), blockColumn, mutableBlockPos2, i3, i4, i5);
                }
            }
        }
    }
    
    protected int getSurfaceDepth(final int x, final int z) {
        final double value = this.surfaceNoise.getValue(x, 0.0, z);
        return (int)(value * 2.75 + 3.0 + this.noiseRandom.at(x, 0, z).nextDouble() * 0.25);
    }
    
    protected double getSurfaceSecondary(final int x, final int z) {
        return this.surfaceSecondaryNoise.getValue(x, 0.0, z);
    }
    
    private boolean isStone(final BlockState state) {
        return !state.isAir() && state.getFluidState().isEmpty();
    }
    
    public int getSeaLevel() {
        return this.seaLevel;
    }
    
    @Deprecated
    public Optional<BlockState> topMaterial(final SurfaceRules.RuleSource rule, final CarvingContext context, final Function<BlockPos, Holder<Biome>> biomeGetter, final ChunkAccess chunk, final NoiseChunk noiseChunk, final BlockPos pos, final boolean hasFluid) {
        final SurfaceRules.Context context2 = new SurfaceRules.Context(this, context.randomState(), chunk, noiseChunk, biomeGetter, context.registryAccess().lookupOrThrow((ResourceKey<? extends Registry<? extends Biome>>)Registries.BIOME), context);
        final SurfaceRules.SurfaceRule surfaceRule = rule.apply(context2);
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        context2.updateXZ(x, z);
        context2.updateY(1, 1, hasFluid ? (y + 1) : Integer.MIN_VALUE, x, y, z);
        final BlockState blockState = surfaceRule.tryApply(x, y, z);
        return Optional.ofNullable(blockState);
    }
    
    private void erodedBadlandsExtension(final BlockColumn blockColumn, final int x, final int z, final int height, final LevelHeightAccessor level) {
        final double d = 0.2;
        final double min = Math.min(Math.abs(this.badlandsSurfaceNoise.getValue(x, 0.0, z) * 8.25), this.badlandsPillarNoise.getValue(x * 0.2, 0.0, z * 0.2) * 15.0);
        if (min > 0.0) {
            final double d2 = 0.75;
            final double d3 = 1.5;
            final double abs = Math.abs(this.badlandsPillarRoofNoise.getValue(x * 0.75, 0.0, z * 0.75) * 1.5);
            final double d4 = 64.0 + Math.min(min * min * 2.5, Math.ceil(abs * 50.0) + 24.0);
            final int floor = Mth.floor(d4);
            if (height <= floor) {
                for (int i = floor; i >= level.getMinY(); --i) {
                    final BlockState block = blockColumn.getBlock(i);
                    if (block.is(this.defaultBlock.getBlock())) {
                        break;
                    }
                    if (block.is(Blocks.WATER)) {
                        return;
                    }
                }
                for (int i = floor; i >= level.getMinY() && blockColumn.getBlock(i).isAir(); --i) {
                    blockColumn.setBlock(i, this.defaultBlock);
                }
            }
        }
    }
    
    private void frozenOceanExtension(final int minSurfaceLevel, final Biome biome, final BlockColumn blockColumn, final BlockPos.MutableBlockPos topWaterPos, final int x, final int z, final int height) {
        final double d = 1.28;
        final double min = Math.min(Math.abs(this.icebergSurfaceNoise.getValue(x, 0.0, z) * 8.25), this.icebergPillarNoise.getValue(x * 1.28, 0.0, z * 1.28) * 15.0);
        if (min > 1.8) {
            final double d2 = 1.17;
            final double d3 = 1.5;
            final double abs = Math.abs(this.icebergPillarRoofNoise.getValue(x * 1.17, 0.0, z * 1.17) * 1.5);
            double min2 = Math.min(min * min * 1.2, Math.ceil(abs * 40.0) + 14.0);
            if (biome.shouldMeltFrozenOceanIcebergSlightly(topWaterPos.set(x, this.seaLevel, z), this.seaLevel)) {
                min2 -= 2.0;
            }
            double d4;
            if (min2 > 2.0) {
                d4 = this.seaLevel - min2 - 7.0;
                min2 += this.seaLevel;
            }
            else {
                min2 = 0.0;
                d4 = 0.0;
            }
            final double d5 = min2;
            final RandomSource randomSource = this.noiseRandom.at(x, 0, z);
            final int i = 2 + randomSource.nextInt(4);
            final int i2 = this.seaLevel + 18 + randomSource.nextInt(10);
            int i3 = 0;
            for (int max = Math.max(height, (int)min2 + 1); max >= minSurfaceLevel; --max) {
                if ((blockColumn.getBlock(max).isAir() && max < (int)d5 && randomSource.nextDouble() > 0.01) || (blockColumn.getBlock(max).is(Blocks.WATER) && max > (int)d4 && max < this.seaLevel && d4 != 0.0 && randomSource.nextDouble() > 0.15)) {
                    if (i3 <= i && max > i2) {
                        blockColumn.setBlock(max, SurfaceSystem.SNOW_BLOCK);
                        ++i3;
                    }
                    else {
                        blockColumn.setBlock(max, SurfaceSystem.PACKED_ICE);
                    }
                }
            }
        }
    }
    
    private static BlockState[] generateBands(final RandomSource random) {
        final BlockState[] blockStates = new BlockState[192];
        Arrays.fill(blockStates, SurfaceSystem.TERRACOTTA);
        for (int i = 0; i < blockStates.length; ++i) {
            i += random.nextInt(5) + 1;
            if (i < blockStates.length) {
                blockStates[i] = SurfaceSystem.ORANGE_TERRACOTTA;
            }
        }
        makeBands(random, blockStates, 1, SurfaceSystem.YELLOW_TERRACOTTA);
        makeBands(random, blockStates, 2, SurfaceSystem.BROWN_TERRACOTTA);
        makeBands(random, blockStates, 1, SurfaceSystem.RED_TERRACOTTA);
        for (int ix = random.nextIntBetweenInclusive(9, 15), i2 = 0, i3 = 0; i2 < ix && i3 < blockStates.length; ++i2, i3 += random.nextInt(16) + 4) {
            blockStates[i3] = SurfaceSystem.WHITE_TERRACOTTA;
            if (i3 - 1 > 0 && random.nextBoolean()) {
                blockStates[i3 - 1] = SurfaceSystem.LIGHT_GRAY_TERRACOTTA;
            }
            if (i3 + 1 < blockStates.length && random.nextBoolean()) {
                blockStates[i3 + 1] = SurfaceSystem.LIGHT_GRAY_TERRACOTTA;
            }
        }
        return blockStates;
    }
    
    private static void makeBands(final RandomSource random, final BlockState[] output, final int minSize, final BlockState state) {
        for (int randomInt = random.nextIntBetweenInclusive(6, 15), i = 0; i < randomInt; ++i) {
            for (int i2 = minSize + random.nextInt(3), randomInt2 = random.nextInt(output.length), i3 = 0; randomInt2 + i3 < output.length && i3 < i2; ++i3) {
                output[randomInt2 + i3] = state;
            }
        }
    }
    
    protected BlockState getBand(final int x, final int y, final int z) {
        final int i = (int)Math.round(this.clayBandsOffsetNoise.getValue(x, 0.0, z) * 4.0);
        return this.clayBands[(y + i + this.clayBands.length) % this.clayBands.length];
    }
    
    static {
        WHITE_TERRACOTTA = Blocks.WHITE_TERRACOTTA.defaultBlockState();
        ORANGE_TERRACOTTA = Blocks.ORANGE_TERRACOTTA.defaultBlockState();
        TERRACOTTA = Blocks.TERRACOTTA.defaultBlockState();
        YELLOW_TERRACOTTA = Blocks.YELLOW_TERRACOTTA.defaultBlockState();
        BROWN_TERRACOTTA = Blocks.BROWN_TERRACOTTA.defaultBlockState();
        RED_TERRACOTTA = Blocks.RED_TERRACOTTA.defaultBlockState();
        LIGHT_GRAY_TERRACOTTA = Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState();
        PACKED_ICE = Blocks.PACKED_ICE.defaultBlockState();
        SNOW_BLOCK = Blocks.SNOW_BLOCK.defaultBlockState();
    }
}
