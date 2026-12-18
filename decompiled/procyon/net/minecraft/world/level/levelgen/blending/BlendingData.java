// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.blending;

import java.util.function.Function;
import com.google.common.primitives.Doubles;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.minecraft.core.QuartPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.util.Mth;
import java.util.EnumSet;
import net.minecraft.core.Direction8;
import java.util.Set;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.server.level.WorldGenRegion;
import it.unimi.dsi.fastutil.doubles.DoubleArrays;
import net.minecraft.core.SectionPos;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.util.Util;
import java.util.Arrays;
import java.util.Optional;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import java.util.List;
import net.minecraft.world.level.LevelHeightAccessor;

public class BlendingData
{
    private static final double BLENDING_DENSITY_FACTOR = 0.1;
    protected static final int CELL_WIDTH = 4;
    protected static final int CELL_HEIGHT = 8;
    protected static final int CELL_RATIO = 2;
    private static final double SOLID_DENSITY = 1.0;
    private static final double AIR_DENSITY = -1.0;
    private static final int CELLS_PER_SECTION_Y = 2;
    private static final int QUARTS_PER_SECTION;
    private static final int CELL_HORIZONTAL_MAX_INDEX_INSIDE;
    private static final int CELL_HORIZONTAL_MAX_INDEX_OUTSIDE;
    private static final int CELL_COLUMN_INSIDE_COUNT;
    private static final int CELL_COLUMN_OUTSIDE_COUNT;
    static final int CELL_COLUMN_COUNT;
    private final LevelHeightAccessor areaWithOldGeneration;
    private static final List<Block> SURFACE_BLOCKS;
    protected static final double NO_VALUE = Double.MAX_VALUE;
    private boolean hasCalculatedData;
    private final double[] heights;
    private final List<List<Holder<Biome>>> biomes;
    private final transient double[][] densities;
    
    private BlendingData(final int sectionX, final int sectionZ, final Optional<double[]> heights) {
        this.heights = heights.orElseGet(() -> Util.make(new double[BlendingData.CELL_COLUMN_COUNT], doubles -> Arrays.fill(doubles, Double.MAX_VALUE)));
        this.densities = new double[BlendingData.CELL_COLUMN_COUNT][];
        final ObjectArrayList<List<Holder<Biome>>> list = new ObjectArrayList<List<Holder<Biome>>>(BlendingData.CELL_COLUMN_COUNT);
        list.size(BlendingData.CELL_COLUMN_COUNT);
        this.biomes = list;
        final int blockPosX = SectionPos.sectionToBlockCoord(sectionX);
        final int i = SectionPos.sectionToBlockCoord(sectionZ) - blockPosX;
        this.areaWithOldGeneration = LevelHeightAccessor.create(blockPosX, i);
    }
    
    public static BlendingData unpack(final Packed packed) {
        return (packed == null) ? null : new BlendingData(packed.minSection(), packed.maxSection(), packed.heights());
    }
    
    public Packed pack() {
        boolean flag = false;
        for (final double d : this.heights) {
            if (d != Double.MAX_VALUE) {
                flag = true;
                break;
            }
        }
        return new Packed(this.areaWithOldGeneration.getMinSectionY(), this.areaWithOldGeneration.getMaxSectionY() + 1, flag ? Optional.of(DoubleArrays.copy(this.heights)) : Optional.empty());
    }
    
    public static BlendingData getOrUpdateBlendingData(final WorldGenRegion region, final int chunkX, final int chunkZ) {
        final ChunkAccess chunk = region.getChunk(chunkX, chunkZ);
        final BlendingData blendingData = chunk.getBlendingData();
        if (blendingData != null && !chunk.getHighestGeneratedStatus().isBefore(ChunkStatus.BIOMES)) {
            blendingData.calculateData(chunk, sideByGenerationAge(region, chunkX, chunkZ, false));
            return blendingData;
        }
        return null;
    }
    
    public static Set<Direction8> sideByGenerationAge(final WorldGenLevel level, final int chunkX, final int chunkZ, final boolean oldNoiseGeneration) {
        final Set<Direction8> set = EnumSet.noneOf(Direction8.class);
        for (final Direction8 direction8 : Direction8.values()) {
            final int i = chunkX + direction8.getStepX();
            final int i2 = chunkZ + direction8.getStepZ();
            if (level.getChunk(i, i2).isOldNoiseGeneration() == oldNoiseGeneration) {
                set.add(direction8);
            }
        }
        return set;
    }
    
    private void calculateData(final ChunkAccess chunk, final Set<Direction8> directions) {
        if (!this.hasCalculatedData) {
            if (directions.contains(Direction8.NORTH) || directions.contains(Direction8.WEST) || directions.contains(Direction8.NORTH_WEST)) {
                this.addValuesForColumn(getInsideIndex(0, 0), chunk, 0, 0);
            }
            if (directions.contains(Direction8.NORTH)) {
                for (int i = 1; i < BlendingData.QUARTS_PER_SECTION; ++i) {
                    this.addValuesForColumn(getInsideIndex(i, 0), chunk, 4 * i, 0);
                }
            }
            if (directions.contains(Direction8.WEST)) {
                for (int i = 1; i < BlendingData.QUARTS_PER_SECTION; ++i) {
                    this.addValuesForColumn(getInsideIndex(0, i), chunk, 0, 4 * i);
                }
            }
            if (directions.contains(Direction8.EAST)) {
                for (int i = 1; i < BlendingData.QUARTS_PER_SECTION; ++i) {
                    this.addValuesForColumn(getOutsideIndex(BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE, i), chunk, 15, 4 * i);
                }
            }
            if (directions.contains(Direction8.SOUTH)) {
                for (int i = 0; i < BlendingData.QUARTS_PER_SECTION; ++i) {
                    this.addValuesForColumn(getOutsideIndex(i, BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE), chunk, 4 * i, 15);
                }
            }
            if (directions.contains(Direction8.EAST) && directions.contains(Direction8.NORTH_EAST)) {
                this.addValuesForColumn(getOutsideIndex(BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE, 0), chunk, 15, 0);
            }
            if (directions.contains(Direction8.EAST) && directions.contains(Direction8.SOUTH) && directions.contains(Direction8.SOUTH_EAST)) {
                this.addValuesForColumn(getOutsideIndex(BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE, BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE), chunk, 15, 15);
            }
            this.hasCalculatedData = true;
        }
    }
    
    private void addValuesForColumn(final int index, final ChunkAccess chunk, final int x, final int z) {
        if (this.heights[index] == Double.MAX_VALUE) {
            this.heights[index] = this.getHeightAtXZ(chunk, x, z);
        }
        this.densities[index] = this.getDensityColumn(chunk, x, z, Mth.floor(this.heights[index]));
        this.biomes.set(index, this.getBiomeColumn(chunk, x, z));
    }
    
    private int getHeightAtXZ(final ChunkAccess chunk, final int x, final int z) {
        int min;
        if (chunk.hasPrimedHeightmap(Heightmap.Types.WORLD_SURFACE_WG)) {
            min = Math.min(chunk.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z), this.areaWithOldGeneration.getMaxY());
        }
        else {
            min = this.areaWithOldGeneration.getMaxY();
        }
        final int minY = this.areaWithOldGeneration.getMinY();
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(x, min, z);
        while (mutableBlockPos.getY() > minY) {
            if (BlendingData.SURFACE_BLOCKS.contains(chunk.getBlockState(mutableBlockPos).getBlock())) {
                return mutableBlockPos.getY();
            }
            mutableBlockPos.move(Direction.DOWN);
        }
        return minY;
    }
    
    private static double read1(final ChunkAccess chunk, final BlockPos.MutableBlockPos pos) {
        return isGround(chunk, pos.move(Direction.DOWN)) ? 1.0 : -1.0;
    }
    
    private static double read7(final ChunkAccess chunk, final BlockPos.MutableBlockPos pos) {
        double d = 0.0;
        for (int i = 0; i < 7; ++i) {
            d += read1(chunk, pos);
        }
        return d;
    }
    
    private double[] getDensityColumn(final ChunkAccess chunk, final int x, final int z, final int height) {
        final double[] doubles = new double[this.cellCountPerColumn()];
        Arrays.fill(doubles, -1.0);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(x, this.areaWithOldGeneration.getMaxY() + 1, z);
        double d = read7(chunk, mutableBlockPos);
        for (int i = doubles.length - 2; i >= 0; --i) {
            final double d2 = read1(chunk, mutableBlockPos);
            final double d3 = read7(chunk, mutableBlockPos);
            doubles[i] = (d + d2 + d3) / 15.0;
            d = d3;
        }
        int i = this.getCellYIndex(Mth.floorDiv(height, 8));
        if (i >= 0 && i < doubles.length - 1) {
            final double d2 = (height + 0.5) % 8.0 / 8.0;
            final double d3 = (1.0 - d2) / d2;
            final double d4 = Math.max(d3, 1.0) * 0.25;
            doubles[i + 1] = -d3 / d4;
            doubles[i] = 1.0 / d4;
        }
        return doubles;
    }
    
    private List<Holder<Biome>> getBiomeColumn(final ChunkAccess chunk, final int x, final int z) {
        final ObjectArrayList<Holder<Biome>> list = new ObjectArrayList<Holder<Biome>>(this.quartCountPerColumn());
        list.size(this.quartCountPerColumn());
        for (int i = 0; i < list.size(); ++i) {
            final int i2 = i + QuartPos.fromBlock(this.areaWithOldGeneration.getMinY());
            list.set(i, chunk.getNoiseBiome(QuartPos.fromBlock(x), i2, QuartPos.fromBlock(z)));
        }
        return list;
    }
    
    private static boolean isGround(final ChunkAccess chunk, final BlockPos pos) {
        final BlockState blockState = chunk.getBlockState(pos);
        return !blockState.isAir() && !blockState.is(BlockTags.LEAVES) && !blockState.is(BlockTags.LOGS) && !blockState.is(Blocks.BROWN_MUSHROOM_BLOCK) && !blockState.is(Blocks.RED_MUSHROOM_BLOCK) && !blockState.getCollisionShape(chunk, pos).isEmpty();
    }
    
    protected double getHeight(final int x, final int y, final int z) {
        if (x == BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE || z == BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE) {
            return this.heights[getOutsideIndex(x, z)];
        }
        return (x != 0 && z != 0) ? Double.MAX_VALUE : this.heights[getInsideIndex(x, z)];
    }
    
    private double getDensity(final double[] heights, final int y) {
        if (heights == null) {
            return Double.MAX_VALUE;
        }
        final int cellYIndex = this.getCellYIndex(y);
        return (cellYIndex >= 0 && cellYIndex < heights.length) ? (heights[cellYIndex] * 0.1) : Double.MAX_VALUE;
    }
    
    protected double getDensity(final int x, final int y, final int z) {
        if (y == this.getMinY()) {
            return 0.1;
        }
        if (x == BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE || z == BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE) {
            return this.getDensity(this.densities[getOutsideIndex(x, z)], y);
        }
        return (x != 0 && z != 0) ? Double.MAX_VALUE : this.getDensity(this.densities[getInsideIndex(x, z)], y);
    }
    
    protected void iterateBiomes(final int x, final int y, final int z, final BiomeConsumer consumer) {
        if (y >= QuartPos.fromBlock(this.areaWithOldGeneration.getMinY()) && y <= QuartPos.fromBlock(this.areaWithOldGeneration.getMaxY())) {
            final int i = y - QuartPos.fromBlock(this.areaWithOldGeneration.getMinY());
            for (int i2 = 0; i2 < this.biomes.size(); ++i2) {
                final List<Holder<Biome>> list = this.biomes.get(i2);
                if (list != null) {
                    final Holder<Biome> holder = list.get(i);
                    if (holder != null) {
                        consumer.consume(x + getX(i2), z + getZ(i2), holder);
                    }
                }
            }
        }
    }
    
    protected void iterateHeights(final int x, final int z, final HeightConsumer consumer) {
        for (int i = 0; i < this.heights.length; ++i) {
            final double d = this.heights[i];
            if (d != Double.MAX_VALUE) {
                consumer.consume(x + getX(i), z + getZ(i), d);
            }
        }
    }
    
    protected void iterateDensities(final int x, final int z, final int minY, final int maxY, final DensityConsumer consumer) {
        final int columnMinY = this.getColumnMinY();
        final int max = Math.max(0, minY - columnMinY);
        final int min = Math.min(this.cellCountPerColumn(), maxY - columnMinY);
        for (int i = 0; i < this.densities.length; ++i) {
            final double[] doubles = this.densities[i];
            if (doubles != null) {
                final int i2 = x + getX(i);
                final int i3 = z + getZ(i);
                for (int i4 = max; i4 < min; ++i4) {
                    consumer.consume(i2, i4 + columnMinY, i3, doubles[i4] * 0.1);
                }
            }
        }
    }
    
    private int cellCountPerColumn() {
        return this.areaWithOldGeneration.getSectionsCount() * 2;
    }
    
    private int quartCountPerColumn() {
        return QuartPos.fromSection(this.areaWithOldGeneration.getSectionsCount());
    }
    
    private int getColumnMinY() {
        return this.getMinY() + 1;
    }
    
    private int getMinY() {
        return this.areaWithOldGeneration.getMinSectionY() * 2;
    }
    
    private int getCellYIndex(final int y) {
        return y - this.getColumnMinY();
    }
    
    private static int getInsideIndex(final int x, final int z) {
        return BlendingData.CELL_HORIZONTAL_MAX_INDEX_INSIDE - x + z;
    }
    
    private static int getOutsideIndex(final int x, final int z) {
        return BlendingData.CELL_COLUMN_INSIDE_COUNT + x + BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - z;
    }
    
    private static int getX(final int index) {
        if (index < BlendingData.CELL_COLUMN_INSIDE_COUNT) {
            return zeroIfNegative(BlendingData.CELL_HORIZONTAL_MAX_INDEX_INSIDE - index);
        }
        final int i = index - BlendingData.CELL_COLUMN_INSIDE_COUNT;
        return BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - zeroIfNegative(BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - i);
    }
    
    private static int getZ(final int index) {
        if (index < BlendingData.CELL_COLUMN_INSIDE_COUNT) {
            return zeroIfNegative(index - BlendingData.CELL_HORIZONTAL_MAX_INDEX_INSIDE);
        }
        final int i = index - BlendingData.CELL_COLUMN_INSIDE_COUNT;
        return BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE - zeroIfNegative(i - BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE);
    }
    
    private static int zeroIfNegative(final int value) {
        return value & ~(value >> 31);
    }
    
    public LevelHeightAccessor getAreaWithOldGeneration() {
        return this.areaWithOldGeneration;
    }
    
    static {
        QUARTS_PER_SECTION = QuartPos.fromBlock(16);
        CELL_HORIZONTAL_MAX_INDEX_INSIDE = BlendingData.QUARTS_PER_SECTION - 1;
        CELL_HORIZONTAL_MAX_INDEX_OUTSIDE = BlendingData.QUARTS_PER_SECTION;
        CELL_COLUMN_INSIDE_COUNT = 2 * BlendingData.CELL_HORIZONTAL_MAX_INDEX_INSIDE + 1;
        CELL_COLUMN_OUTSIDE_COUNT = 2 * BlendingData.CELL_HORIZONTAL_MAX_INDEX_OUTSIDE + 1;
        CELL_COLUMN_COUNT = BlendingData.CELL_COLUMN_INSIDE_COUNT + BlendingData.CELL_COLUMN_OUTSIDE_COUNT;
        SURFACE_BLOCKS = List.of(new Block[] { Blocks.PODZOL, Blocks.GRAVEL, Blocks.GRASS_BLOCK, Blocks.STONE, Blocks.COARSE_DIRT, Blocks.SAND, Blocks.RED_SAND, Blocks.MYCELIUM, Blocks.SNOW_BLOCK, Blocks.TERRACOTTA, Blocks.DIRT });
    }
    
    record Packed(int minSection, int maxSection, Optional<double[]> heights) {
        private static final Codec<double[]> DOUBLE_ARRAY_CODEC;
        public static final Codec<Packed> CODEC;
        
        private static DataResult<Packed> validateArraySize(final Packed packed) {
            return (packed.heights.isPresent() && packed.heights.get().length != BlendingData.CELL_COLUMN_COUNT) ? DataResult.error(() -> "heights has to be of length " + BlendingData.CELL_COLUMN_COUNT) : DataResult.success(packed);
        }
        
        static {
            DOUBLE_ARRAY_CODEC = Codec.DOUBLE.listOf().xmap((Function<? super List<Object>, ? extends double[]>)Doubles::toArray, (Function<? super double[], ? extends List<Object>>)Doubles::asList);
            CODEC = RecordCodecBuilder.create(instance -> instance.group(Codec.INT.fieldOf("min_section").forGetter(Packed::minSection), Codec.INT.fieldOf("max_section").forGetter(Packed::maxSection), Packed.DOUBLE_ARRAY_CODEC.lenientOptionalFieldOf("heights").forGetter(Packed::heights)).apply(instance, Packed::new)).validate(Packed::validateArraySize);
        }
    }
    
    protected interface BiomeConsumer
    {
        void consume(final int p0, final int p1, final Holder<Biome> p2);
    }
    
    protected interface HeightConsumer
    {
        void consume(final int p0, final int p1, final double p2);
    }
    
    protected interface DensityConsumer
    {
        void consume(final int p0, final int p1, final int p2, final double p3);
    }
}
