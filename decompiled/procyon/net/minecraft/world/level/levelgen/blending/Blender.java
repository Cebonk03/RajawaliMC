// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blending;

import net.minecraft.util.RandomSource;
import net.minecraft.data.worldgen.NoiseData;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.biome.Climate;
import java.util.List;
import com.google.common.collect.Lists;
import net.minecraft.world.level.chunk.CarvingMask;
import java.util.Map;
import net.minecraft.core.Direction8;
import com.google.common.collect.ImmutableMap;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.tags.BlockTags;
import java.util.Iterator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.apache.commons.lang3.mutable.MutableObject;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.levelgen.DensityFunction;
import it.unimi.dsi.fastutil.longs.LongObjectBiConsumer;
import org.apache.commons.lang3.mutable.MutableDouble;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.util.Mth;
import net.minecraft.SharedConstants;
import net.minecraft.server.level.WorldGenRegion;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class Blender
{
    private static final Blender EMPTY;
    private static final NormalNoise SHIFT_NOISE;
    private static final int HEIGHT_BLENDING_RANGE_CELLS;
    private static final int HEIGHT_BLENDING_RANGE_CHUNKS;
    private static final int DENSITY_BLENDING_RANGE_CELLS = 2;
    private static final int DENSITY_BLENDING_RANGE_CHUNKS;
    private static final double OLD_CHUNK_XZ_RADIUS = 8.0;
    private final Long2ObjectOpenHashMap<BlendingData> heightAndBiomeBlendingData;
    private final Long2ObjectOpenHashMap<BlendingData> densityBlendingData;
    
    public static Blender empty() {
        return Blender.EMPTY;
    }
    
    public static Blender of(final WorldGenRegion region) {
        if (SharedConstants.DEBUG_DISABLE_BLENDING || region == null) {
            return Blender.EMPTY;
        }
        final ChunkPos center = region.getCenter();
        if (!region.isOldChunkAround(center, Blender.HEIGHT_BLENDING_RANGE_CHUNKS)) {
            return Blender.EMPTY;
        }
        final Long2ObjectOpenHashMap<BlendingData> map = new Long2ObjectOpenHashMap<BlendingData>();
        final Long2ObjectOpenHashMap<BlendingData> map2 = new Long2ObjectOpenHashMap<BlendingData>();
        final int squared = Mth.square(Blender.HEIGHT_BLENDING_RANGE_CHUNKS + 1);
        for (int i = -Blender.HEIGHT_BLENDING_RANGE_CHUNKS; i <= Blender.HEIGHT_BLENDING_RANGE_CHUNKS; ++i) {
            for (int i2 = -Blender.HEIGHT_BLENDING_RANGE_CHUNKS; i2 <= Blender.HEIGHT_BLENDING_RANGE_CHUNKS; ++i2) {
                if (i * i + i2 * i2 <= squared) {
                    final int i3 = center.x + i;
                    final int i4 = center.z + i2;
                    final BlendingData orUpdateBlendingData = BlendingData.getOrUpdateBlendingData(region, i3, i4);
                    if (orUpdateBlendingData != null) {
                        map.put(ChunkPos.asLong(i3, i4), orUpdateBlendingData);
                        if (i >= -Blender.DENSITY_BLENDING_RANGE_CHUNKS && i <= Blender.DENSITY_BLENDING_RANGE_CHUNKS && i2 >= -Blender.DENSITY_BLENDING_RANGE_CHUNKS && i2 <= Blender.DENSITY_BLENDING_RANGE_CHUNKS) {
                            map2.put(ChunkPos.asLong(i3, i4), orUpdateBlendingData);
                        }
                    }
                }
            }
        }
        return (map.isEmpty() && map2.isEmpty()) ? Blender.EMPTY : new Blender(map, map2);
    }
    
    Blender(final Long2ObjectOpenHashMap<BlendingData> heightAndBiomeBlendingData, final Long2ObjectOpenHashMap<BlendingData> densityBlendingData) {
        this.heightAndBiomeBlendingData = heightAndBiomeBlendingData;
        this.densityBlendingData = densityBlendingData;
    }
    
    public boolean isEmpty() {
        return this.heightAndBiomeBlendingData.isEmpty() && this.densityBlendingData.isEmpty();
    }
    
    public BlendingOutput blendOffsetAndFactor(final int x, final int z) {
        final int quartPosX = QuartPos.fromBlock(x);
        final int quartPosZ = QuartPos.fromBlock(z);
        final double blendingDataValue = this.getBlendingDataValue(quartPosX, 0, quartPosZ, BlendingData::getHeight);
        if (blendingDataValue != Double.MAX_VALUE) {
            return new BlendingOutput(0.0, heightToOffset(blendingDataValue));
        }
        final MutableDouble mutableDouble = new MutableDouble(0.0);
        final MutableDouble mutableDouble2 = new MutableDouble(0.0);
        final MutableDouble mutableDouble3 = new MutableDouble(Double.POSITIVE_INFINITY);
        this.heightAndBiomeBlendingData.forEach((it.unimi.dsi.fastutil.longs.LongObjectBiConsumer<? super BlendingData>)((l, blendingData) -> blendingData.iterateHeights(QuartPos.fromSection(ChunkPos.getX(l)), QuartPos.fromSection(ChunkPos.getZ(l)), (x1, z1, height) -> {
            final double d2 = Mth.length((float)(quartPosX - x1), (float)(quartPosZ - z1));
            if (d2 <= Blender.HEIGHT_BLENDING_RANGE_CELLS) {
                if (d2 < mutableDouble3.doubleValue()) {
                    mutableDouble3.setValue(d2);
                }
                final double d3 = 1.0 / (d2 * d2 * d2 * d2);
                mutableDouble2.add(height * d3);
                mutableDouble.add(d3);
            }
        })));
        if (mutableDouble3.doubleValue() == Double.POSITIVE_INFINITY) {
            return new BlendingOutput(1.0, 0.0);
        }
        final double d = mutableDouble2.doubleValue() / mutableDouble.doubleValue();
        double d2 = Mth.clamp(mutableDouble3.doubleValue() / (Blender.HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0, 1.0);
        d2 = 3.0 * d2 * d2 - 2.0 * d2 * d2 * d2;
        return new BlendingOutput(d2, heightToOffset(d));
    }
    
    private static double heightToOffset(final double height) {
        final double d = 1.0;
        final double d2 = height + 0.5;
        final double d3 = Mth.positiveModulo(d2, 8.0);
        return 1.0 * (32.0 * (d2 - 128.0) - 3.0 * (d2 - 120.0) * d3 + 3.0 * d3 * d3) / (128.0 * (32.0 - 3.0 * d3));
    }
    
    public double blendDensity(final DensityFunction.FunctionContext context, final double density) {
        final int quartPosX = QuartPos.fromBlock(context.blockX());
        final int i = context.blockY() / 8;
        final int quartPosZ = QuartPos.fromBlock(context.blockZ());
        final double blendingDataValue = this.getBlendingDataValue(quartPosX, i, quartPosZ, BlendingData::getDensity);
        if (blendingDataValue != Double.MAX_VALUE) {
            return blendingDataValue;
        }
        final MutableDouble mutableDouble = new MutableDouble(0.0);
        final MutableDouble mutableDouble2 = new MutableDouble(0.0);
        final MutableDouble mutableDouble3 = new MutableDouble(Double.POSITIVE_INFINITY);
        this.densityBlendingData.forEach((it.unimi.dsi.fastutil.longs.LongObjectBiConsumer<? super BlendingData>)((l, blendingData) -> blendingData.iterateDensities(QuartPos.fromSection(ChunkPos.getX(l)), QuartPos.fromSection(ChunkPos.getZ(l)), i - 1, i + 1, (x, y, z, density1) -> {
            final double len = Mth.length(quartPosX - x, (i - y) * 2, quartPosZ - z);
            if (len <= 2.0) {
                if (len < mutableDouble3.doubleValue()) {
                    mutableDouble3.setValue(len);
                }
                final double d2 = 1.0 / (len * len * len * len);
                mutableDouble2.add(density1 * d2);
                mutableDouble.add(d2);
            }
        })));
        if (mutableDouble3.doubleValue() == Double.POSITIVE_INFINITY) {
            return density;
        }
        final double d = mutableDouble2.doubleValue() / mutableDouble.doubleValue();
        final double d2 = Mth.clamp(mutableDouble3.doubleValue() / 3.0, 0.0, 1.0);
        return Mth.lerp(d2, d, density);
    }
    
    private double getBlendingDataValue(final int x, final int y, final int z, final CellValueGetter getter) {
        final int sectionPosX = QuartPos.toSection(x);
        final int sectionPosZ = QuartPos.toSection(z);
        final boolean flag = (x & 0x3) == 0x0;
        final boolean flag2 = (z & 0x3) == 0x0;
        double blendingDataValue = this.getBlendingDataValue(getter, sectionPosX, sectionPosZ, x, y, z);
        if (blendingDataValue == Double.MAX_VALUE) {
            if (flag && flag2) {
                blendingDataValue = this.getBlendingDataValue(getter, sectionPosX - 1, sectionPosZ - 1, x, y, z);
            }
            if (blendingDataValue == Double.MAX_VALUE) {
                if (flag) {
                    blendingDataValue = this.getBlendingDataValue(getter, sectionPosX - 1, sectionPosZ, x, y, z);
                }
                if (blendingDataValue == Double.MAX_VALUE && flag2) {
                    blendingDataValue = this.getBlendingDataValue(getter, sectionPosX, sectionPosZ - 1, x, y, z);
                }
            }
        }
        return blendingDataValue;
    }
    
    private double getBlendingDataValue(final CellValueGetter getter, final int sectionX, final int sectionZ, final int x, final int y, final int z) {
        final BlendingData blendingData = this.heightAndBiomeBlendingData.get(ChunkPos.asLong(sectionX, sectionZ));
        return (blendingData != null) ? getter.get(blendingData, x - QuartPos.fromSection(sectionX), y, z - QuartPos.fromSection(sectionZ)) : Double.MAX_VALUE;
    }
    
    public BiomeResolver getBiomeResolver(final BiomeResolver resolver) {
        return (x, y, z, sampler) -> {
            final Holder<Biome> holder = this.blendBiome(x, y, z);
            return (holder == null) ? resolver.getNoiseBiome(x, y, z, sampler) : holder;
        };
    }
    
    private Holder<Biome> blendBiome(final int x, final int y, final int z) {
        final MutableDouble mutableDouble = new MutableDouble(Double.POSITIVE_INFINITY);
        final MutableObject<Holder<Biome>> mutableObject = new MutableObject<Holder<Biome>>();
        this.heightAndBiomeBlendingData.forEach((it.unimi.dsi.fastutil.longs.LongObjectBiConsumer<? super BlendingData>)((l, blendingData) -> blendingData.iterateBiomes(QuartPos.fromSection(ChunkPos.getX(l)), y, QuartPos.fromSection(ChunkPos.getZ(l)), (x1, z1, biome) -> {
            final double d2 = Mth.length((float)(x - x1), (float)(z - z1));
            if (d2 <= Blender.HEIGHT_BLENDING_RANGE_CELLS && d2 < mutableDouble.doubleValue()) {
                mutableObject.setValue(biome);
                mutableDouble.setValue(d2);
            }
        })));
        if (mutableDouble.doubleValue() == Double.POSITIVE_INFINITY) {
            return null;
        }
        final double d = Blender.SHIFT_NOISE.getValue(x, 0.0, z) * 12.0;
        final double d2 = Mth.clamp((mutableDouble.doubleValue() + d) / (Blender.HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0, 1.0);
        return (d2 > 0.5) ? null : mutableObject.get();
    }
    
    public static void generateBorderTicks(final WorldGenRegion region, final ChunkAccess chunk) {
        if (!SharedConstants.DEBUG_DISABLE_BLENDING) {
            final ChunkPos pos = chunk.getPos();
            final boolean isOldNoiseGeneration = chunk.isOldNoiseGeneration();
            final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            final BlockPos blockPos = new BlockPos(pos.getMinBlockX(), 0, pos.getMinBlockZ());
            final BlendingData blendingData = chunk.getBlendingData();
            if (blendingData != null) {
                final int minY = blendingData.getAreaWithOldGeneration().getMinY();
                final int maxY = blendingData.getAreaWithOldGeneration().getMaxY();
                if (isOldNoiseGeneration) {
                    for (int i = 0; i < 16; ++i) {
                        for (int i2 = 0; i2 < 16; ++i2) {
                            generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, i, minY - 1, i2));
                            generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, i, minY, i2));
                            generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, i, maxY, i2));
                            generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, i, maxY + 1, i2));
                        }
                    }
                }
                for (final Direction direction : Direction.Plane.HORIZONTAL) {
                    if (region.getChunk(pos.x + direction.getStepX(), pos.z + direction.getStepZ()).isOldNoiseGeneration() != isOldNoiseGeneration) {
                        final int i3 = (direction == Direction.EAST) ? 15 : 0;
                        final int i4 = (direction == Direction.WEST) ? 0 : 15;
                        final int i5 = (direction == Direction.SOUTH) ? 15 : 0;
                        final int i6 = (direction == Direction.NORTH) ? 0 : 15;
                        for (int i7 = i3; i7 <= i4; ++i7) {
                            for (int i8 = i5; i8 <= i6; ++i8) {
                                for (int i9 = Math.min(maxY, chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, i7, i8)) + 1, i10 = minY; i10 < i9; ++i10) {
                                    generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, i7, i10, i8));
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    
    private static void generateBorderTick(final ChunkAccess chunk, final BlockPos pos) {
        final BlockState blockState = chunk.getBlockState(pos);
        if (blockState.is(BlockTags.LEAVES)) {
            chunk.markPosForPostprocessing(pos);
        }
        final FluidState fluidState = chunk.getFluidState(pos);
        if (!fluidState.isEmpty()) {
            chunk.markPosForPostprocessing(pos);
        }
    }
    
    public static void addAroundOldChunksCarvingMaskFilter(final WorldGenLevel level, final ProtoChunk chunk) {
        if (!SharedConstants.DEBUG_DISABLE_BLENDING) {
            final ChunkPos pos = chunk.getPos();
            final ImmutableMap.Builder<Direction8, BlendingData> builder = ImmutableMap.builder();
            for (final Direction8 direction8 : Direction8.values()) {
                final int i = pos.x + direction8.getStepX();
                final int i2 = pos.z + direction8.getStepZ();
                final BlendingData blendingData = level.getChunk(i, i2).getBlendingData();
                if (blendingData != null) {
                    builder.put(direction8, blendingData);
                }
            }
            final ImmutableMap<Direction8, BlendingData> map = builder.build();
            if (chunk.isOldNoiseGeneration() || !map.isEmpty()) {
                final DistanceGetter distanceGetter = makeOldChunkDistanceGetter(chunk.getBlendingData(), map);
                final CarvingMask.Mask mask = (x, y, z) -> {
                    final double d = x + 0.5 + Blender.SHIFT_NOISE.getValue(x, y, z) * 4.0;
                    final double d2 = y + 0.5 + Blender.SHIFT_NOISE.getValue(y, z, x) * 4.0;
                    final double d3 = z + 0.5 + Blender.SHIFT_NOISE.getValue(z, x, y) * 4.0;
                    return distanceGetter.getDistance(d, d2, d3) < 4.0;
                };
                chunk.getOrCreateCarvingMask().setAdditionalMask(mask);
            }
        }
    }
    
    public static DistanceGetter makeOldChunkDistanceGetter(final BlendingData blendingData, final Map<Direction8, BlendingData> surroundingBlendingData) {
        final List<DistanceGetter> list = (List<DistanceGetter>)Lists.newArrayList();
        if (blendingData != null) {
            list.add(makeOffsetOldChunkDistanceGetter(null, blendingData));
        }
        surroundingBlendingData.forEach((direction8, blendingData1) -> list.add(makeOffsetOldChunkDistanceGetter(direction8, blendingData1)));
        return (x, y, z) -> {
            double d = Double.POSITIVE_INFINITY;
            list.iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final DistanceGetter distanceGetter = iterator.next();
                final double distance = distanceGetter.getDistance(x, y, z);
                if (distance < d) {
                    d = distance;
                }
            }
            return d;
        };
    }
    
    private static DistanceGetter makeOffsetOldChunkDistanceGetter(final Direction8 direction, final BlendingData blendingData) {
        double d = 0.0;
        double d2 = 0.0;
        if (direction != null) {
            for (final Direction direction2 : direction.getDirections()) {
                d += direction2.getStepX() * 16;
                d2 += direction2.getStepZ() * 16;
            }
        }
        final double d3 = d;
        final double d4 = d2;
        final double d5 = blendingData.getAreaWithOldGeneration().getHeight() / 2.0;
        final double d6 = blendingData.getAreaWithOldGeneration().getMinY() + d5;
        return (z, d6, d7) -> distanceToCube(z - 8.0 - d2, d6 - d5, d7 - 8.0 - d3, 8.0, d4, 8.0);
    }
    
    private static double distanceToCube(final double x1, final double y1, final double z1, final double x2, final double y2, final double z2) {
        final double d = Math.abs(x1) - x2;
        final double d2 = Math.abs(y1) - y2;
        final double d3 = Math.abs(z1) - z2;
        return Mth.length(Math.max(0.0, d), Math.max(0.0, d2), Math.max(0.0, d3));
    }
    
    static {
        EMPTY = new Blender(new Long2ObjectOpenHashMap()) {
            @Override
            public BlendingOutput blendOffsetAndFactor(final int x, final int z) {
                return new BlendingOutput(1.0, 0.0);
            }
            
            @Override
            public double blendDensity(final DensityFunction.FunctionContext context, final double density) {
                return density;
            }
            
            @Override
            public BiomeResolver getBiomeResolver(final BiomeResolver resolver) {
                return resolver;
            }
        };
        SHIFT_NOISE = NormalNoise.create(new XoroshiroRandomSource(42L), NoiseData.DEFAULT_SHIFT);
        HEIGHT_BLENDING_RANGE_CELLS = QuartPos.fromSection(7) - 1;
        HEIGHT_BLENDING_RANGE_CHUNKS = QuartPos.toSection(Blender.HEIGHT_BLENDING_RANGE_CELLS + 3);
        DENSITY_BLENDING_RANGE_CHUNKS = QuartPos.toSection(5);
    }
    
    record BlendingOutput(double alpha, double blendingOffset) {}
    
    interface CellValueGetter
    {
        double get(final BlendingData p0, final int p1, final int p2, final int p3);
    }
    
    public interface DistanceGetter
    {
        double getDistance(final double p0, final double p1, final double p2);
    }
}
