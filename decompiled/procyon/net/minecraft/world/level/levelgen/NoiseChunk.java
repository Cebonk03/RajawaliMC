// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.util.KeyDispatchDataCodec;
import java.util.function.Function;
import java.util.Iterator;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.material.MaterialRuleList;
import java.util.ArrayList;
import net.minecraft.core.SectionPos;
import java.util.Arrays;
import net.minecraft.core.QuartPos;
import com.google.common.collect.Lists;
import net.minecraft.util.Mth;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.HashMap;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.blending.Blender;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import java.util.Map;
import java.util.List;

public class NoiseChunk implements DensityFunction.ContextProvider, DensityFunction.FunctionContext
{
    final int cellCountXZ;
    final int cellCountY;
    final int cellNoiseMinY;
    private final int firstCellX;
    private final int firstCellZ;
    final int firstNoiseX;
    final int firstNoiseZ;
    final List<NoiseInterpolator> interpolators;
    final List<CacheAllInCell> cellCaches;
    private final Map<DensityFunction, DensityFunction> wrapped;
    private final Long2IntMap preliminarySurfaceLevelCache;
    private final Aquifer aquifer;
    private final DensityFunction preliminarySurfaceLevel;
    private final BlockStateFiller blockStateRule;
    private final Blender blender;
    private final FlatCache blendAlpha;
    private final FlatCache blendOffset;
    private final DensityFunctions.BeardifierOrMarker beardifier;
    private long lastBlendingDataPos;
    private Blender.BlendingOutput lastBlendingOutput;
    final int noiseSizeXZ;
    final int cellWidth;
    final int cellHeight;
    boolean interpolating;
    boolean fillingCell;
    private int cellStartBlockX;
    int cellStartBlockY;
    private int cellStartBlockZ;
    int inCellX;
    int inCellY;
    int inCellZ;
    long interpolationCounter;
    long arrayInterpolationCounter;
    int arrayIndex;
    private final DensityFunction.ContextProvider sliceFillingContextProvider;
    
    public static NoiseChunk forChunk(final ChunkAccess chunk, final RandomState state, final DensityFunctions.BeardifierOrMarker beardifierOrMarker, final NoiseGeneratorSettings noiseGeneratorSettings, final Aquifer.FluidPicker fluidPicke, final Blender blender) {
        final NoiseSettings noiseSettings = noiseGeneratorSettings.noiseSettings().clampToHeightAccessor(chunk);
        final ChunkPos pos = chunk.getPos();
        final int i = 16 / noiseSettings.getCellWidth();
        return new NoiseChunk(i, state, pos.getMinBlockX(), pos.getMinBlockZ(), noiseSettings, beardifierOrMarker, noiseGeneratorSettings, fluidPicke, blender);
    }
    
    public NoiseChunk(final int cellCountXZ, final RandomState random, final int firstNoiseX, final int firstNoiseZ, final NoiseSettings noiseSettings, final DensityFunctions.BeardifierOrMarker beardifier, final NoiseGeneratorSettings noiseGeneratorSettings, final Aquifer.FluidPicker fluidPicker, final Blender blendifier) {
        this.wrapped = new HashMap<DensityFunction, DensityFunction>();
        this.preliminarySurfaceLevelCache = new Long2IntOpenHashMap();
        this.lastBlendingDataPos = ChunkPos.INVALID_CHUNK_POS;
        this.lastBlendingOutput = new Blender.BlendingOutput(1.0, 0.0);
        this.sliceFillingContextProvider = new DensityFunction.ContextProvider() {
            @Override
            public DensityFunction.FunctionContext forIndex(final int arrayIndex) {
                NoiseChunk.this.cellStartBlockY = (arrayIndex + NoiseChunk.this.cellNoiseMinY) * NoiseChunk.this.cellHeight;
                final NoiseChunk this$0 = NoiseChunk.this;
                ++this$0.interpolationCounter;
                NoiseChunk.this.inCellY = 0;
                NoiseChunk.this.arrayIndex = arrayIndex;
                return NoiseChunk.this;
            }
            
            @Override
            public void fillAllDirectly(final double[] values, final DensityFunction function) {
                for (int i = 0; i < NoiseChunk.this.cellCountY + 1; ++i) {
                    NoiseChunk.this.cellStartBlockY = (i + NoiseChunk.this.cellNoiseMinY) * NoiseChunk.this.cellHeight;
                    final NoiseChunk this$0 = NoiseChunk.this;
                    ++this$0.interpolationCounter;
                    NoiseChunk.this.inCellY = 0;
                    values[NoiseChunk.this.arrayIndex = i] = function.compute(NoiseChunk.this);
                }
            }
        };
        this.cellWidth = noiseSettings.getCellWidth();
        this.cellHeight = noiseSettings.getCellHeight();
        this.cellCountXZ = cellCountXZ;
        this.cellCountY = Mth.floorDiv(noiseSettings.height(), this.cellHeight);
        this.cellNoiseMinY = Mth.floorDiv(noiseSettings.minY(), this.cellHeight);
        this.firstCellX = Math.floorDiv(firstNoiseX, this.cellWidth);
        this.firstCellZ = Math.floorDiv(firstNoiseZ, this.cellWidth);
        this.interpolators = (List<NoiseInterpolator>)Lists.newArrayList();
        this.cellCaches = (List<CacheAllInCell>)Lists.newArrayList();
        this.firstNoiseX = QuartPos.fromBlock(firstNoiseX);
        this.firstNoiseZ = QuartPos.fromBlock(firstNoiseZ);
        this.noiseSizeXZ = QuartPos.fromBlock(cellCountXZ * this.cellWidth);
        this.blender = blendifier;
        this.beardifier = beardifier;
        this.blendAlpha = new FlatCache(new BlendAlpha(), false);
        this.blendOffset = new FlatCache(new BlendOffset(), false);
        if (!blendifier.isEmpty()) {
            for (int i = 0; i <= this.noiseSizeXZ; ++i) {
                final int i2 = this.firstNoiseX + i;
                final int blockPosCoord = QuartPos.toBlock(i2);
                for (int i3 = 0; i3 <= this.noiseSizeXZ; ++i3) {
                    final int i4 = this.firstNoiseZ + i3;
                    final int blockPosCoord2 = QuartPos.toBlock(i4);
                    final Blender.BlendingOutput blendingOutput = blendifier.blendOffsetAndFactor(blockPosCoord, blockPosCoord2);
                    this.blendAlpha.values[i + i3 * this.blendAlpha.sizeXZ] = blendingOutput.alpha();
                    this.blendOffset.values[i + i3 * this.blendOffset.sizeXZ] = blendingOutput.blendingOffset();
                }
            }
        }
        else {
            Arrays.fill(this.blendAlpha.values, 1.0);
            Arrays.fill(this.blendOffset.values, 0.0);
        }
        final NoiseRouter noiseRouter = random.router();
        final NoiseRouter noiseRouter2 = noiseRouter.mapAll(this::wrap);
        this.preliminarySurfaceLevel = noiseRouter2.preliminarySurfaceLevel();
        if (!noiseGeneratorSettings.isAquifersEnabled()) {
            this.aquifer = Aquifer.createDisabled(fluidPicker);
        }
        else {
            final int blockPosCoord = SectionPos.blockToSectionCoord(firstNoiseX);
            final int i3 = SectionPos.blockToSectionCoord(firstNoiseZ);
            this.aquifer = Aquifer.create(this, new ChunkPos(blockPosCoord, i3), noiseRouter2, random.aquiferRandom(), noiseSettings.minY(), noiseSettings.height(), fluidPicker);
        }
        final List<BlockStateFiller> list = new ArrayList<BlockStateFiller>();
        final DensityFunction densityFunction = DensityFunctions.cacheAllInCell(DensityFunctions.add(noiseRouter2.finalDensity(), DensityFunctions.BeardifierMarker.INSTANCE)).mapAll(this::wrap);
        list.add(context -> this.aquifer.computeSubstance(context, densityFunction.compute(context)));
        if (noiseGeneratorSettings.oreVeinsEnabled()) {
            list.add(OreVeinifier.create(noiseRouter2.veinToggle(), noiseRouter2.veinRidged(), noiseRouter2.veinGap(), random.oreRandom()));
        }
        this.blockStateRule = new MaterialRuleList(list.toArray(new BlockStateFiller[0]));
    }
    
    protected Climate.Sampler cachedClimateSampler(final NoiseRouter noiseRouter, final List<Climate.ParameterPoint> points) {
        return new Climate.Sampler(noiseRouter.temperature().mapAll(this::wrap), noiseRouter.vegetation().mapAll(this::wrap), noiseRouter.continents().mapAll(this::wrap), noiseRouter.erosion().mapAll(this::wrap), noiseRouter.depth().mapAll(this::wrap), noiseRouter.ridges().mapAll(this::wrap), points);
    }
    
    protected BlockState getInterpolatedState() {
        return this.blockStateRule.calculate(this);
    }
    
    @Override
    public int blockX() {
        return this.cellStartBlockX + this.inCellX;
    }
    
    @Override
    public int blockY() {
        return this.cellStartBlockY + this.inCellY;
    }
    
    @Override
    public int blockZ() {
        return this.cellStartBlockZ + this.inCellZ;
    }
    
    public int maxPreliminarySurfaceLevel(final int minX, final int minZ, final int maxX, final int maxZ) {
        int i = Integer.MIN_VALUE;
        for (int i2 = minZ; i2 <= maxZ; i2 += 4) {
            for (int i3 = minX; i3 <= maxX; i3 += 4) {
                final int i4 = this.preliminarySurfaceLevel(i3, i2);
                if (i4 > i) {
                    i = i4;
                }
            }
        }
        return i;
    }
    
    public int preliminarySurfaceLevel(final int x, final int z) {
        final int blockPosCoord = QuartPos.toBlock(QuartPos.fromBlock(x));
        final int blockPosCoord2 = QuartPos.toBlock(QuartPos.fromBlock(z));
        return this.preliminarySurfaceLevelCache.computeIfAbsent(ColumnPos.asLong(blockPosCoord, blockPosCoord2), this::computePreliminarySurfaceLevel);
    }
    
    private int computePreliminarySurfaceLevel(final long packedChunkPos) {
        final int x = ColumnPos.getX(packedChunkPos);
        final int z = ColumnPos.getZ(packedChunkPos);
        return Mth.floor(this.preliminarySurfaceLevel.compute(new DensityFunction.SinglePointContext(x, 0, z)));
    }
    
    @Override
    public Blender getBlender() {
        return this.blender;
    }
    
    private void fillSlice(final boolean isSlice0, final int start) {
        this.cellStartBlockX = start * this.cellWidth;
        this.inCellX = 0;
        for (int i = 0; i < this.cellCountXZ + 1; ++i) {
            final int i2 = this.firstCellZ + i;
            this.cellStartBlockZ = i2 * this.cellWidth;
            this.inCellZ = 0;
            ++this.arrayInterpolationCounter;
            for (final NoiseInterpolator noiseInterpolator : this.interpolators) {
                final double[] doubles = (isSlice0 ? noiseInterpolator.slice0 : noiseInterpolator.slice1)[i];
                noiseInterpolator.fillArray(doubles, this.sliceFillingContextProvider);
            }
        }
        ++this.arrayInterpolationCounter;
    }
    
    public void initializeForFirstCellX() {
        if (this.interpolating) {
            throw new IllegalStateException("Staring interpolation twice");
        }
        this.interpolating = true;
        this.interpolationCounter = 0L;
        this.fillSlice(true, this.firstCellX);
    }
    
    public void advanceCellX(final int increment) {
        this.fillSlice(false, this.firstCellX + increment + 1);
        this.cellStartBlockX = (this.firstCellX + increment) * this.cellWidth;
    }
    
    @Override
    public NoiseChunk forIndex(final int arrayIndex) {
        final int i = Math.floorMod(arrayIndex, this.cellWidth);
        final int i2 = Math.floorDiv(arrayIndex, this.cellWidth);
        final int i3 = Math.floorMod(i2, this.cellWidth);
        final int i4 = this.cellHeight - 1 - Math.floorDiv(i2, this.cellWidth);
        this.inCellX = i3;
        this.inCellY = i4;
        this.inCellZ = i;
        this.arrayIndex = arrayIndex;
        return this;
    }
    
    @Override
    public void fillAllDirectly(final double[] values, final DensityFunction function) {
        this.arrayIndex = 0;
        for (int i = this.cellHeight - 1; i >= 0; --i) {
            this.inCellY = i;
            for (int i2 = 0; i2 < this.cellWidth; ++i2) {
                this.inCellX = i2;
                for (int i3 = 0; i3 < this.cellWidth; ++i3) {
                    this.inCellZ = i3;
                    values[this.arrayIndex++] = function.compute(this);
                }
            }
        }
    }
    
    public void selectCellYZ(final int y, final int z) {
        for (final NoiseInterpolator noiseInterpolator : this.interpolators) {
            noiseInterpolator.selectCellYZ(y, z);
        }
        this.fillingCell = true;
        this.cellStartBlockY = (y + this.cellNoiseMinY) * this.cellHeight;
        this.cellStartBlockZ = (this.firstCellZ + z) * this.cellWidth;
        ++this.arrayInterpolationCounter;
        for (final CacheAllInCell cacheAllInCell : this.cellCaches) {
            cacheAllInCell.noiseFiller.fillArray(cacheAllInCell.values, this);
        }
        ++this.arrayInterpolationCounter;
        this.fillingCell = false;
    }
    
    public void updateForY(final int cellEndBlockY, final double y) {
        this.inCellY = cellEndBlockY - this.cellStartBlockY;
        for (final NoiseInterpolator noiseInterpolator : this.interpolators) {
            noiseInterpolator.updateForY(y);
        }
    }
    
    public void updateForX(final int cellEndBlockX, final double x) {
        this.inCellX = cellEndBlockX - this.cellStartBlockX;
        for (final NoiseInterpolator noiseInterpolator : this.interpolators) {
            noiseInterpolator.updateForX(x);
        }
    }
    
    public void updateForZ(final int cellEndBlockZ, final double z) {
        this.inCellZ = cellEndBlockZ - this.cellStartBlockZ;
        ++this.interpolationCounter;
        for (final NoiseInterpolator noiseInterpolator : this.interpolators) {
            noiseInterpolator.updateForZ(z);
        }
    }
    
    public void stopInterpolation() {
        if (!this.interpolating) {
            throw new IllegalStateException("Staring interpolation twice");
        }
        this.interpolating = false;
    }
    
    public void swapSlices() {
        this.interpolators.forEach(NoiseInterpolator::swapSlices);
    }
    
    public Aquifer aquifer() {
        return this.aquifer;
    }
    
    protected int cellWidth() {
        return this.cellWidth;
    }
    
    protected int cellHeight() {
        return this.cellHeight;
    }
    
    Blender.BlendingOutput getOrComputeBlendingOutput(final int chunkX, final int chunkZ) {
        final long packedChunkPos = ChunkPos.asLong(chunkX, chunkZ);
        if (this.lastBlendingDataPos == packedChunkPos) {
            return this.lastBlendingOutput;
        }
        this.lastBlendingDataPos = packedChunkPos;
        final Blender.BlendingOutput blendingOutput = this.blender.blendOffsetAndFactor(chunkX, chunkZ);
        return this.lastBlendingOutput = blendingOutput;
    }
    
    protected DensityFunction wrap(final DensityFunction densityFunction) {
        return this.wrapped.computeIfAbsent(densityFunction, this::wrapNew);
    }
    
    private DensityFunction wrapNew(final DensityFunction densityFunction) {
        if (densityFunction instanceof final DensityFunctions.Marker marker) {
            return switch (marker.type()) {
                default -> throw new MatchException(null, null);
                case Interpolated -> new NoiseInterpolator(marker.wrapped());
                case FlatCache -> new FlatCache(marker.wrapped(), true);
                case Cache2D -> new Cache2D(marker.wrapped());
                case CacheOnce -> new CacheOnce(marker.wrapped());
                case CacheAllInCell -> new CacheAllInCell(marker.wrapped());
            };
        }
        if (this.blender != Blender.empty()) {
            if (densityFunction == DensityFunctions.BlendAlpha.INSTANCE) {
                return this.blendAlpha;
            }
            if (densityFunction == DensityFunctions.BlendOffset.INSTANCE) {
                return this.blendOffset;
            }
        }
        if (densityFunction == DensityFunctions.BeardifierMarker.INSTANCE) {
            return this.beardifier;
        }
        DensityFunction densityFunction2;
        if (densityFunction instanceof final DensityFunctions.HolderHolder holderHolder) {
            densityFunction2 = holderHolder.function().value();
        }
        else {
            densityFunction2 = densityFunction;
        }
        return densityFunction2;
    }
    
    class BlendAlpha implements NoiseChunkDensityFunction
    {
        @Override
        public DensityFunction wrapped() {
            return DensityFunctions.BlendAlpha.INSTANCE;
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return this.wrapped().mapAll(visitor);
        }
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            return NoiseChunk.this.getOrComputeBlendingOutput(context.blockX(), context.blockZ()).alpha();
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }
        
        @Override
        public double minValue() {
            return 0.0;
        }
        
        @Override
        public double maxValue() {
            return 1.0;
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return DensityFunctions.BlendAlpha.CODEC;
        }
    }
    
    class BlendOffset implements NoiseChunkDensityFunction
    {
        @Override
        public DensityFunction wrapped() {
            return DensityFunctions.BlendOffset.INSTANCE;
        }
        
        @Override
        public DensityFunction mapAll(final DensityFunction.Visitor visitor) {
            return this.wrapped().mapAll(visitor);
        }
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            return NoiseChunk.this.getOrComputeBlendingOutput(context.blockX(), context.blockZ()).blendingOffset();
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }
        
        @Override
        public double minValue() {
            return Double.NEGATIVE_INFINITY;
        }
        
        @Override
        public double maxValue() {
            return Double.POSITIVE_INFINITY;
        }
        
        @Override
        public KeyDispatchDataCodec<? extends DensityFunction> codec() {
            return DensityFunctions.BlendOffset.CODEC;
        }
    }
    
    static class Cache2D implements DensityFunctions.MarkerOrMarked, NoiseChunkDensityFunction
    {
        private final DensityFunction function;
        private long lastPos2D;
        private double lastValue;
        
        Cache2D(final DensityFunction function) {
            this.lastPos2D = ChunkPos.INVALID_CHUNK_POS;
            this.function = function;
        }
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            final int i = context.blockX();
            final int i2 = context.blockZ();
            final long packedChunkPos = ChunkPos.asLong(i, i2);
            if (this.lastPos2D == packedChunkPos) {
                return this.lastValue;
            }
            this.lastPos2D = packedChunkPos;
            final double d = this.function.compute(context);
            return this.lastValue = d;
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            this.function.fillArray(array, contextProvider);
        }
        
        @Override
        public DensityFunction wrapped() {
            return this.function;
        }
        
        @Override
        public DensityFunctions.Marker.Type type() {
            return DensityFunctions.Marker.Type.Cache2D;
        }
    }
    
    class CacheAllInCell implements DensityFunctions.MarkerOrMarked, NoiseChunkDensityFunction
    {
        final DensityFunction noiseFiller;
        final double[] values;
        
        CacheAllInCell(final DensityFunction noiseFiller) {
            this.noiseFiller = noiseFiller;
            this.values = new double[NoiseChunk.this.cellWidth * NoiseChunk.this.cellWidth * NoiseChunk.this.cellHeight];
            NoiseChunk.this.cellCaches.add(this);
        }
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            if (context != NoiseChunk.this) {
                return this.noiseFiller.compute(context);
            }
            if (!NoiseChunk.this.interpolating) {
                throw new IllegalStateException("Trying to sample interpolator outside the interpolation loop");
            }
            final int i = NoiseChunk.this.inCellX;
            final int i2 = NoiseChunk.this.inCellY;
            final int i3 = NoiseChunk.this.inCellZ;
            return (i >= 0 && i2 >= 0 && i3 >= 0 && i < NoiseChunk.this.cellWidth && i2 < NoiseChunk.this.cellHeight && i3 < NoiseChunk.this.cellWidth) ? this.values[((NoiseChunk.this.cellHeight - 1 - i2) * NoiseChunk.this.cellWidth + i) * NoiseChunk.this.cellWidth + i3] : this.noiseFiller.compute(context);
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }
        
        @Override
        public DensityFunction wrapped() {
            return this.noiseFiller;
        }
        
        @Override
        public DensityFunctions.Marker.Type type() {
            return DensityFunctions.Marker.Type.CacheAllInCell;
        }
    }
    
    class CacheOnce implements DensityFunctions.MarkerOrMarked, NoiseChunkDensityFunction
    {
        private final DensityFunction function;
        private long lastCounter;
        private long lastArrayCounter;
        private double lastValue;
        private double[] lastArray;
        
        CacheOnce(final DensityFunction function) {
            this.function = function;
        }
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            if (context != NoiseChunk.this) {
                return this.function.compute(context);
            }
            if (this.lastArray != null && this.lastArrayCounter == NoiseChunk.this.arrayInterpolationCounter) {
                return this.lastArray[NoiseChunk.this.arrayIndex];
            }
            if (this.lastCounter == NoiseChunk.this.interpolationCounter) {
                return this.lastValue;
            }
            this.lastCounter = NoiseChunk.this.interpolationCounter;
            final double d = this.function.compute(context);
            return this.lastValue = d;
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            if (this.lastArray != null && this.lastArrayCounter == NoiseChunk.this.arrayInterpolationCounter) {
                System.arraycopy(this.lastArray, 0, array, 0, array.length);
            }
            else {
                this.wrapped().fillArray(array, contextProvider);
                if (this.lastArray != null && this.lastArray.length == array.length) {
                    System.arraycopy(array, 0, this.lastArray, 0, array.length);
                }
                else {
                    this.lastArray = array.clone();
                }
                this.lastArrayCounter = NoiseChunk.this.arrayInterpolationCounter;
            }
        }
        
        @Override
        public DensityFunction wrapped() {
            return this.function;
        }
        
        @Override
        public DensityFunctions.Marker.Type type() {
            return DensityFunctions.Marker.Type.CacheOnce;
        }
    }
    
    class FlatCache implements DensityFunctions.MarkerOrMarked, NoiseChunkDensityFunction
    {
        private final DensityFunction noiseFiller;
        final double[] values;
        final int sizeXZ;
        
        FlatCache(final DensityFunction noiseFiller, final boolean computeValues) {
            this.noiseFiller = noiseFiller;
            this.sizeXZ = NoiseChunk.this.noiseSizeXZ + 1;
            this.values = new double[this.sizeXZ * this.sizeXZ];
            if (computeValues) {
                for (int i = 0; i <= NoiseChunk.this.noiseSizeXZ; ++i) {
                    final int i2 = NoiseChunk.this.firstNoiseX + i;
                    final int blockPosCoord = QuartPos.toBlock(i2);
                    for (int i3 = 0; i3 <= NoiseChunk.this.noiseSizeXZ; ++i3) {
                        final int i4 = NoiseChunk.this.firstNoiseZ + i3;
                        final int blockPosCoord2 = QuartPos.toBlock(i4);
                        this.values[i + i3 * this.sizeXZ] = noiseFiller.compute(new DensityFunction.SinglePointContext(blockPosCoord, 0, blockPosCoord2));
                    }
                }
            }
        }
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            final int quartPosX = QuartPos.fromBlock(context.blockX());
            final int quartPosZ = QuartPos.fromBlock(context.blockZ());
            final int i = quartPosX - NoiseChunk.this.firstNoiseX;
            final int i2 = quartPosZ - NoiseChunk.this.firstNoiseZ;
            return (i >= 0 && i2 >= 0 && i < this.sizeXZ && i2 < this.sizeXZ) ? this.values[i + i2 * this.sizeXZ] : this.noiseFiller.compute(context);
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            contextProvider.fillAllDirectly(array, this);
        }
        
        @Override
        public DensityFunction wrapped() {
            return this.noiseFiller;
        }
        
        @Override
        public DensityFunctions.Marker.Type type() {
            return DensityFunctions.Marker.Type.FlatCache;
        }
    }
    
    interface NoiseChunkDensityFunction extends DensityFunction
    {
        DensityFunction wrapped();
        
        default double minValue() {
            return this.wrapped().minValue();
        }
        
        default double maxValue() {
            return this.wrapped().maxValue();
        }
    }
    
    public class NoiseInterpolator implements DensityFunctions.MarkerOrMarked, NoiseChunkDensityFunction
    {
        double[][] slice0;
        double[][] slice1;
        private final DensityFunction noiseFiller;
        private double noise000;
        private double noise001;
        private double noise100;
        private double noise101;
        private double noise010;
        private double noise011;
        private double noise110;
        private double noise111;
        private double valueXZ00;
        private double valueXZ10;
        private double valueXZ01;
        private double valueXZ11;
        private double valueZ0;
        private double valueZ1;
        private double value;
        
        NoiseInterpolator(final DensityFunction noiseFiller) {
            this.noiseFiller = noiseFiller;
            this.slice0 = this.allocateSlice(NoiseChunk.this.cellCountY, NoiseChunk.this.cellCountXZ);
            this.slice1 = this.allocateSlice(NoiseChunk.this.cellCountY, NoiseChunk.this.cellCountXZ);
            NoiseChunk.this.interpolators.add(this);
        }
        
        private double[][] allocateSlice(final int cellCountY, final int cellCountXZ) {
            final int i = cellCountXZ + 1;
            final int i2 = cellCountY + 1;
            final double[][] doubles = new double[i][i2];
            for (int i3 = 0; i3 < i; ++i3) {
                doubles[i3] = new double[i2];
            }
            return doubles;
        }
        
        void selectCellYZ(final int y, final int z) {
            this.noise000 = this.slice0[z][y];
            this.noise001 = this.slice0[z + 1][y];
            this.noise100 = this.slice1[z][y];
            this.noise101 = this.slice1[z + 1][y];
            this.noise010 = this.slice0[z][y + 1];
            this.noise011 = this.slice0[z + 1][y + 1];
            this.noise110 = this.slice1[z][y + 1];
            this.noise111 = this.slice1[z + 1][y + 1];
        }
        
        void updateForY(final double y) {
            this.valueXZ00 = Mth.lerp(y, this.noise000, this.noise010);
            this.valueXZ10 = Mth.lerp(y, this.noise100, this.noise110);
            this.valueXZ01 = Mth.lerp(y, this.noise001, this.noise011);
            this.valueXZ11 = Mth.lerp(y, this.noise101, this.noise111);
        }
        
        void updateForX(final double x) {
            this.valueZ0 = Mth.lerp(x, this.valueXZ00, this.valueXZ10);
            this.valueZ1 = Mth.lerp(x, this.valueXZ01, this.valueXZ11);
        }
        
        void updateForZ(final double z) {
            this.value = Mth.lerp(z, this.valueZ0, this.valueZ1);
        }
        
        @Override
        public double compute(final DensityFunction.FunctionContext context) {
            if (context != NoiseChunk.this) {
                return this.noiseFiller.compute(context);
            }
            if (!NoiseChunk.this.interpolating) {
                throw new IllegalStateException("Trying to sample interpolator outside the interpolation loop");
            }
            return NoiseChunk.this.fillingCell ? Mth.lerp3(NoiseChunk.this.inCellX / (double)NoiseChunk.this.cellWidth, NoiseChunk.this.inCellY / (double)NoiseChunk.this.cellHeight, NoiseChunk.this.inCellZ / (double)NoiseChunk.this.cellWidth, this.noise000, this.noise100, this.noise010, this.noise110, this.noise001, this.noise101, this.noise011, this.noise111) : this.value;
        }
        
        @Override
        public void fillArray(final double[] array, final DensityFunction.ContextProvider contextProvider) {
            if (NoiseChunk.this.fillingCell) {
                contextProvider.fillAllDirectly(array, this);
            }
            else {
                this.wrapped().fillArray(array, contextProvider);
            }
        }
        
        @Override
        public DensityFunction wrapped() {
            return this.noiseFiller;
        }
        
        private void swapSlices() {
            final double[][] doubles = this.slice0;
            this.slice0 = this.slice1;
            this.slice1 = doubles;
        }
        
        @Override
        public DensityFunctions.Marker.Type type() {
            return DensityFunctions.Marker.Type.Interpolated;
        }
    }
    
    @FunctionalInterface
    public interface BlockStateFiller
    {
        BlockState calculate(final DensityFunction.FunctionContext p0);
    }
}
