/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.level.levelgen.blending;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction8;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.data.worldgen.NoiseData;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.XoroshiroRandomSource;
import net.minecraft.world.level.levelgen.blending.BlendingData;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.material.FluidState;
import org.apache.commons.lang3.mutable.MutableDouble;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jspecify.annotations.Nullable;

public class Blender {
    private static final Blender EMPTY = new Blender(new Long2ObjectOpenHashMap(), new Long2ObjectOpenHashMap()){
        private static transient /* synthetic */ String agWsuNzIZv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public BlendingOutput blendOffsetAndFactor(int x, int z) {
            return new BlendingOutput(1.0, 0.0);
        }

        @Override
        public double blendDensity(DensityFunction.FunctionContext context, double density) {
            return density;
        }

        @Override
        public BiomeResolver getBiomeResolver(BiomeResolver resolver) {
            return resolver;
        }
    };
    private static final NormalNoise SHIFT_NOISE = NormalNoise.create(new XoroshiroRandomSource(42L), NoiseData.DEFAULT_SHIFT);
    private static final int HEIGHT_BLENDING_RANGE_CELLS = QuartPos.fromSection(7) - 1;
    private static final int HEIGHT_BLENDING_RANGE_CHUNKS = QuartPos.toSection(HEIGHT_BLENDING_RANGE_CELLS + 3);
    private static final int DENSITY_BLENDING_RANGE_CELLS = 2;
    private static final int DENSITY_BLENDING_RANGE_CHUNKS = QuartPos.toSection(5);
    private static final double OLD_CHUNK_XZ_RADIUS = 8.0;
    private final Long2ObjectOpenHashMap<BlendingData> heightAndBiomeBlendingData;
    private final Long2ObjectOpenHashMap<BlendingData> densityBlendingData;
    private static transient /* synthetic */ String bJuQNTlhou = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static Blender empty() {
        return EMPTY;
    }

    public static Blender of(@Nullable WorldGenRegion region) {
        if (!SharedConstants.DEBUG_DISABLE_BLENDING && region != null) {
            ChunkPos center = region.getCenter();
            if (!region.isOldChunkAround(center, HEIGHT_BLENDING_RANGE_CHUNKS)) {
                return EMPTY;
            }
            Long2ObjectOpenHashMap<BlendingData> map = new Long2ObjectOpenHashMap<BlendingData>();
            Long2ObjectOpenHashMap<BlendingData> map1 = new Long2ObjectOpenHashMap<BlendingData>();
            int squared = Mth.square(HEIGHT_BLENDING_RANGE_CHUNKS + 1);
            for (int i = -HEIGHT_BLENDING_RANGE_CHUNKS; i <= HEIGHT_BLENDING_RANGE_CHUNKS; ++i) {
                for (int i1 = -HEIGHT_BLENDING_RANGE_CHUNKS; i1 <= HEIGHT_BLENDING_RANGE_CHUNKS; ++i1) {
                    int i3;
                    int i2;
                    BlendingData orUpdateBlendingData;
                    if (i * i + i1 * i1 > squared || (orUpdateBlendingData = BlendingData.getOrUpdateBlendingData(region, i2 = center.x + i, i3 = center.z + i1)) == null) continue;
                    map.put(ChunkPos.asLong(i2, i3), orUpdateBlendingData);
                    if (i < -DENSITY_BLENDING_RANGE_CHUNKS || i > DENSITY_BLENDING_RANGE_CHUNKS || i1 < -DENSITY_BLENDING_RANGE_CHUNKS || i1 > DENSITY_BLENDING_RANGE_CHUNKS) continue;
                    map1.put(ChunkPos.asLong(i2, i3), orUpdateBlendingData);
                }
            }
            return map.isEmpty() && map1.isEmpty() ? EMPTY : new Blender(map, map1);
        }
        return EMPTY;
    }

    Blender(Long2ObjectOpenHashMap<BlendingData> heightAndBiomeBlendingData, Long2ObjectOpenHashMap<BlendingData> densityBlendingData) {
        this.heightAndBiomeBlendingData = heightAndBiomeBlendingData;
        this.densityBlendingData = densityBlendingData;
    }

    public boolean isEmpty() {
        return this.heightAndBiomeBlendingData.isEmpty() && this.densityBlendingData.isEmpty();
    }

    public BlendingOutput blendOffsetAndFactor(int x, int z) {
        int quartPosZ;
        int quartPosX = QuartPos.fromBlock(x);
        double blendingDataValue = this.getBlendingDataValue(quartPosX, 0, quartPosZ = QuartPos.fromBlock(z), BlendingData::getHeight);
        if (blendingDataValue != Double.MAX_VALUE) {
            return new BlendingOutput(0.0, Blender.heightToOffset(blendingDataValue));
        }
        MutableDouble mutableDouble = new MutableDouble(0.0);
        MutableDouble mutableDouble1 = new MutableDouble(0.0);
        MutableDouble mutableDouble2 = new MutableDouble(Double.POSITIVE_INFINITY);
        this.heightAndBiomeBlendingData.forEach((l, blendingData) -> blendingData.iterateHeights(QuartPos.fromSection(ChunkPos.getX(l)), QuartPos.fromSection(ChunkPos.getZ(l)), (x1, z1, height) -> {
            double d2 = Mth.length(quartPosX - x1, quartPosZ - z1);
            if (!(d2 > (double)HEIGHT_BLENDING_RANGE_CELLS)) {
                if (d2 < mutableDouble2.doubleValue()) {
                    mutableDouble2.setValue(d2);
                }
                double d3 = 1.0 / (d2 * d2 * d2 * d2);
                mutableDouble1.add(height * d3);
                mutableDouble.add(d3);
            }
        }));
        if (mutableDouble2.doubleValue() == Double.POSITIVE_INFINITY) {
            return new BlendingOutput(1.0, 0.0);
        }
        double d = mutableDouble1.doubleValue() / mutableDouble.doubleValue();
        double d1 = Mth.clamp(mutableDouble2.doubleValue() / (double)(HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0, 1.0);
        d1 = 3.0 * d1 * d1 - 2.0 * d1 * d1 * d1;
        return new BlendingOutput(d1, Blender.heightToOffset(d));
    }

    private static double heightToOffset(double height) {
        double d = 1.0;
        double d1 = height + 0.5;
        double d2 = Mth.positiveModulo(d1, 8.0);
        return 1.0 * (32.0 * (d1 - 128.0) - 3.0 * (d1 - 120.0) * d2 + 3.0 * d2 * d2) / (128.0 * (32.0 - 3.0 * d2));
    }

    public double blendDensity(DensityFunction.FunctionContext context, double density) {
        int quartPosZ;
        int i;
        int quartPosX = QuartPos.fromBlock(context.blockX());
        double blendingDataValue = this.getBlendingDataValue(quartPosX, i = context.blockY() / 8, quartPosZ = QuartPos.fromBlock(context.blockZ()), BlendingData::getDensity);
        if (blendingDataValue != Double.MAX_VALUE) {
            return blendingDataValue;
        }
        MutableDouble mutableDouble = new MutableDouble(0.0);
        MutableDouble mutableDouble1 = new MutableDouble(0.0);
        MutableDouble mutableDouble2 = new MutableDouble(Double.POSITIVE_INFINITY);
        this.densityBlendingData.forEach((l, blendingData) -> blendingData.iterateDensities(QuartPos.fromSection(ChunkPos.getX(l)), QuartPos.fromSection(ChunkPos.getZ(l)), i - 1, i + 1, (x, y, z, density1) -> {
            double len = Mth.length(quartPosX - x, (i - y) * 2, quartPosZ - z);
            if (!(len > 2.0)) {
                if (len < mutableDouble2.doubleValue()) {
                    mutableDouble2.setValue(len);
                }
                double d2 = 1.0 / (len * len * len * len);
                mutableDouble1.add(density1 * d2);
                mutableDouble.add(d2);
            }
        }));
        if (mutableDouble2.doubleValue() == Double.POSITIVE_INFINITY) {
            return density;
        }
        double d = mutableDouble1.doubleValue() / mutableDouble.doubleValue();
        double d1 = Mth.clamp(mutableDouble2.doubleValue() / 3.0, 0.0, 1.0);
        return Mth.lerp(d1, d, density);
    }

    private double getBlendingDataValue(int x, int y, int z, CellValueGetter getter) {
        int sectionPosX = QuartPos.toSection(x);
        int sectionPosZ = QuartPos.toSection(z);
        boolean flag = (x & 3) == 0;
        boolean flag1 = (z & 3) == 0;
        double blendingDataValue = this.getBlendingDataValue(getter, sectionPosX, sectionPosZ, x, y, z);
        if (blendingDataValue == Double.MAX_VALUE) {
            if (flag && flag1) {
                blendingDataValue = this.getBlendingDataValue(getter, sectionPosX - 1, sectionPosZ - 1, x, y, z);
            }
            if (blendingDataValue == Double.MAX_VALUE) {
                if (flag) {
                    blendingDataValue = this.getBlendingDataValue(getter, sectionPosX - 1, sectionPosZ, x, y, z);
                }
                if (blendingDataValue == Double.MAX_VALUE && flag1) {
                    blendingDataValue = this.getBlendingDataValue(getter, sectionPosX, sectionPosZ - 1, x, y, z);
                }
            }
        }
        return blendingDataValue;
    }

    private double getBlendingDataValue(CellValueGetter getter, int sectionX, int sectionZ, int x, int y, int z) {
        BlendingData blendingData = this.heightAndBiomeBlendingData.get(ChunkPos.asLong(sectionX, sectionZ));
        return blendingData != null ? getter.get(blendingData, x - QuartPos.fromSection(sectionX), y, z - QuartPos.fromSection(sectionZ)) : Double.MAX_VALUE;
    }

    public BiomeResolver getBiomeResolver(BiomeResolver resolver) {
        return (x, y, z, sampler) -> {
            Holder<Biome> holder = this.blendBiome(x, y, z);
            return holder == null ? resolver.getNoiseBiome(x, y, z, sampler) : holder;
        };
    }

    private Holder<Biome> blendBiome(int x, int y, int z) {
        MutableDouble mutableDouble = new MutableDouble(Double.POSITIVE_INFINITY);
        MutableObject mutableObject = new MutableObject();
        this.heightAndBiomeBlendingData.forEach((l, blendingData) -> blendingData.iterateBiomes(QuartPos.fromSection(ChunkPos.getX(l)), y, QuartPos.fromSection(ChunkPos.getZ(l)), (x1, z1, biome) -> {
            double d2 = Mth.length(x - x1, z - z1);
            if (!(d2 > (double)HEIGHT_BLENDING_RANGE_CELLS) && d2 < mutableDouble.doubleValue()) {
                mutableObject.setValue(biome);
                mutableDouble.setValue(d2);
            }
        }));
        if (mutableDouble.doubleValue() == Double.POSITIVE_INFINITY) {
            return null;
        }
        double d = SHIFT_NOISE.getValue(x, 0.0, z) * 12.0;
        double d1 = Mth.clamp((mutableDouble.doubleValue() + d) / (double)(HEIGHT_BLENDING_RANGE_CELLS + 1), 0.0, 1.0);
        return d1 > 0.5 ? null : (Holder)mutableObject.get();
    }

    public static void generateBorderTicks(WorldGenRegion region, ChunkAccess chunk) {
        if (!SharedConstants.DEBUG_DISABLE_BLENDING) {
            ChunkPos pos = chunk.getPos();
            boolean isOldNoiseGeneration = chunk.isOldNoiseGeneration();
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            BlockPos blockPos = new BlockPos(pos.getMinBlockX(), 0, pos.getMinBlockZ());
            BlendingData blendingData = chunk.getBlendingData();
            if (blendingData != null) {
                int minY = blendingData.getAreaWithOldGeneration().getMinY();
                int maxY = blendingData.getAreaWithOldGeneration().getMaxY();
                if (isOldNoiseGeneration) {
                    for (int i = 0; i < 16; ++i) {
                        for (int i1 = 0; i1 < 16; ++i1) {
                            Blender.generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, i, minY - 1, i1));
                            Blender.generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, i, minY, i1));
                            Blender.generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, i, maxY, i1));
                            Blender.generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, i, maxY + 1, i1));
                        }
                    }
                }
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    if (region.getChunk(pos.x + direction.getStepX(), pos.z + direction.getStepZ()).isOldNoiseGeneration() == isOldNoiseGeneration) continue;
                    int i2 = direction == Direction.EAST ? 15 : 0;
                    int i3 = direction == Direction.WEST ? 0 : 15;
                    int i4 = direction == Direction.SOUTH ? 15 : 0;
                    int i5 = direction == Direction.NORTH ? 0 : 15;
                    for (int i6 = i2; i6 <= i3; ++i6) {
                        for (int i7 = i4; i7 <= i5; ++i7) {
                            int i8 = Math.min(maxY, chunk.getHeight(Heightmap.Types.MOTION_BLOCKING, i6, i7)) + 1;
                            for (int i9 = minY; i9 < i8; ++i9) {
                                Blender.generateBorderTick(chunk, mutableBlockPos.setWithOffset(blockPos, i6, i9, i7));
                            }
                        }
                    }
                }
            }
        }
    }

    private static void generateBorderTick(ChunkAccess chunk, BlockPos pos) {
        FluidState fluidState;
        BlockState blockState = chunk.getBlockState(pos);
        if (blockState.is(BlockTags.LEAVES)) {
            chunk.markPosForPostprocessing(pos);
        }
        if (!(fluidState = chunk.getFluidState(pos)).isEmpty()) {
            chunk.markPosForPostprocessing(pos);
        }
    }

    public static void addAroundOldChunksCarvingMaskFilter(WorldGenLevel level, ProtoChunk chunk) {
        if (!SharedConstants.DEBUG_DISABLE_BLENDING) {
            ChunkPos pos = chunk.getPos();
            ImmutableMap.Builder<Direction8, BlendingData> builder = ImmutableMap.builder();
            for (Direction8 direction8 : Direction8.values()) {
                int i1;
                int i = pos.x + direction8.getStepX();
                BlendingData blendingData = level.getChunk(i, i1 = pos.z + direction8.getStepZ()).getBlendingData();
                if (blendingData == null) continue;
                builder.put(direction8, blendingData);
            }
            ImmutableMap<Direction8, BlendingData> map = builder.build();
            if (chunk.isOldNoiseGeneration() || !map.isEmpty()) {
                DistanceGetter distanceGetter = Blender.makeOldChunkDistanceGetter(chunk.getBlendingData(), map);
                CarvingMask.Mask mask = (x, y, z) -> {
                    double d2;
                    double d1;
                    double d = (double)x + 0.5 + SHIFT_NOISE.getValue(x, y, z) * 4.0;
                    return distanceGetter.getDistance(d, d1 = (double)y + 0.5 + SHIFT_NOISE.getValue(y, z, x) * 4.0, d2 = (double)z + 0.5 + SHIFT_NOISE.getValue(z, x, y) * 4.0) < 4.0;
                };
                chunk.getOrCreateCarvingMask().setAdditionalMask(mask);
            }
        }
    }

    public static DistanceGetter makeOldChunkDistanceGetter(@Nullable BlendingData blendingData, Map<Direction8, BlendingData> surroundingBlendingData) {
        ArrayList<DistanceGetter> list = Lists.newArrayList();
        if (blendingData != null) {
            list.add(Blender.makeOffsetOldChunkDistanceGetter(null, blendingData));
        }
        surroundingBlendingData.forEach((direction8, blendingData1) -> list.add(Blender.makeOffsetOldChunkDistanceGetter(direction8, blendingData1)));
        return (x, y, z) -> {
            double d = Double.POSITIVE_INFINITY;
            for (DistanceGetter distanceGetter : list) {
                double distance = distanceGetter.getDistance(x, y, z);
                if (!(distance < d)) continue;
                d = distance;
            }
            return d;
        };
    }

    private static DistanceGetter makeOffsetOldChunkDistanceGetter(@Nullable Direction8 direction, BlendingData blendingData) {
        double d = 0.0;
        double d1 = 0.0;
        if (direction != null) {
            for (Direction direction1 : direction.getDirections()) {
                d += (double)(direction1.getStepX() * 16);
                d1 += (double)(direction1.getStepZ() * 16);
            }
        }
        double d2 = d;
        double d3 = d1;
        double d4 = (double)blendingData.getAreaWithOldGeneration().getHeight() / 2.0;
        double d5 = (double)blendingData.getAreaWithOldGeneration().getMinY() + d4;
        return (z, d6, d7) -> Blender.distanceToCube(z - 8.0 - d2, d6 - d5, d7 - 8.0 - d3, 8.0, d4, 8.0);
    }

    private static double distanceToCube(double x1, double y1, double z1, double x2, double y2, double z2) {
        double d = Math.abs(x1) - x2;
        double d1 = Math.abs(y1) - y2;
        double d2 = Math.abs(z1) - z2;
        return Mth.length(Math.max(0.0, d), Math.max(0.0, d1), Math.max(0.0, d2));
    }

    static interface CellValueGetter {
        public double get(BlendingData var1, int var2, int var3, int var4);
    }

    public record BlendingOutput(double alpha, double blendingOffset) {
        private static transient /* synthetic */ String SiEFmCnTvl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }

    public static interface DistanceGetter {
        public double getDistance(double var1, double var3, double var5);
    }
}

