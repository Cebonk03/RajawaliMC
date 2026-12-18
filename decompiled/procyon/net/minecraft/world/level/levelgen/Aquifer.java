// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen;

import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;
import net.minecraft.core.SectionPos;
import net.minecraft.util.RandomSource;
import org.apache.commons.lang3.mutable.MutableDouble;
import net.minecraft.core.BlockPos;
import net.minecraft.SharedConstants;
import java.util.Arrays;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.ChunkPos;

public interface Aquifer
{
    default Aquifer create(final NoiseChunk chunk, final ChunkPos chunkPos, final NoiseRouter noiseRouter, final PositionalRandomFactory positionalRandomFactory, final int minY, final int height, final FluidPicker globalFluidPicker) {
        return new NoiseBasedAquifer(chunk, chunkPos, noiseRouter, positionalRandomFactory, minY, height, globalFluidPicker);
    }
    
    default Aquifer createDisabled(final FluidPicker defaultFluid) {
        return new Aquifer() {
            @Override
            public BlockState computeSubstance(final DensityFunction.FunctionContext context, final double substance) {
                return (substance > 0.0) ? null : defaultFluid.computeFluid(context.blockX(), context.blockY(), context.blockZ()).at(context.blockY());
            }
            
            @Override
            public boolean shouldScheduleFluidUpdate() {
                return false;
            }
        };
    }
    
    BlockState computeSubstance(final DensityFunction.FunctionContext p0, final double p1);
    
    boolean shouldScheduleFluidUpdate();
    
    record FluidStatus(int fluidLevel, BlockState fluidType) {
        public BlockState at(final int y) {
            return (y < this.fluidLevel) ? this.fluidType : Blocks.AIR.defaultBlockState();
        }
    }
    
    public static class NoiseBasedAquifer implements Aquifer
    {
        private static final int X_RANGE = 10;
        private static final int Y_RANGE = 9;
        private static final int Z_RANGE = 10;
        private static final int X_SEPARATION = 6;
        private static final int Y_SEPARATION = 3;
        private static final int Z_SEPARATION = 6;
        private static final int X_SPACING = 16;
        private static final int Y_SPACING = 12;
        private static final int Z_SPACING = 16;
        private static final int X_SPACING_SHIFT = 4;
        private static final int Z_SPACING_SHIFT = 4;
        private static final int MAX_REASONABLE_DISTANCE_TO_AQUIFER_CENTER = 11;
        private static final double FLOWING_UPDATE_SIMULARITY;
        private static final int SAMPLE_OFFSET_X = -5;
        private static final int SAMPLE_OFFSET_Y = 1;
        private static final int SAMPLE_OFFSET_Z = -5;
        private static final int MIN_CELL_SAMPLE_X = 0;
        private static final int MIN_CELL_SAMPLE_Y = -1;
        private static final int MIN_CELL_SAMPLE_Z = 0;
        private static final int MAX_CELL_SAMPLE_X = 1;
        private static final int MAX_CELL_SAMPLE_Y = 1;
        private static final int MAX_CELL_SAMPLE_Z = 1;
        private final NoiseChunk noiseChunk;
        private final DensityFunction barrierNoise;
        private final DensityFunction fluidLevelFloodednessNoise;
        private final DensityFunction fluidLevelSpreadNoise;
        private final DensityFunction lavaNoise;
        private final PositionalRandomFactory positionalRandomFactory;
        private final FluidStatus[] aquiferCache;
        private final long[] aquiferLocationCache;
        private final FluidPicker globalFluidPicker;
        private final DensityFunction erosion;
        private final DensityFunction depth;
        private boolean shouldScheduleFluidUpdate;
        private final int skipSamplingAboveY;
        private final int minGridX;
        private final int minGridY;
        private final int minGridZ;
        private final int gridSizeX;
        private final int gridSizeZ;
        private static final int[][] SURFACE_SAMPLING_OFFSETS_IN_CHUNKS;
        
        NoiseBasedAquifer(final NoiseChunk noiseChunk, final ChunkPos chunkPos, final NoiseRouter noiseRouter, final PositionalRandomFactory positionalRandomFactory, final int minY, final int height, final FluidPicker globalFluidPicker) {
            this.noiseChunk = noiseChunk;
            this.barrierNoise = noiseRouter.barrierNoise();
            this.fluidLevelFloodednessNoise = noiseRouter.fluidLevelFloodednessNoise();
            this.fluidLevelSpreadNoise = noiseRouter.fluidLevelSpreadNoise();
            this.lavaNoise = noiseRouter.lavaNoise();
            this.erosion = noiseRouter.erosion();
            this.depth = noiseRouter.depth();
            this.positionalRandomFactory = positionalRandomFactory;
            this.minGridX = gridX(chunkPos.getMinBlockX() - 5) + 0;
            this.globalFluidPicker = globalFluidPicker;
            final int i = gridX(chunkPos.getMaxBlockX() - 5) + 1;
            this.gridSizeX = i - this.minGridX + 1;
            this.minGridY = gridY(minY + 1) - 1;
            final int i2 = gridY(minY + height + 1) + 1;
            final int i3 = i2 - this.minGridY + 1;
            this.minGridZ = gridZ(chunkPos.getMinBlockZ() - 5) + 0;
            final int i4 = gridZ(chunkPos.getMaxBlockZ() - 5) + 1;
            this.gridSizeZ = i4 - this.minGridZ + 1;
            final int i5 = this.gridSizeX * i3 * this.gridSizeZ;
            this.aquiferCache = new FluidStatus[i5];
            Arrays.fill(this.aquiferLocationCache = new long[i5], Long.MAX_VALUE);
            final int i6 = this.adjustSurfaceLevel(noiseChunk.maxPreliminarySurfaceLevel(fromGridX(this.minGridX, 0), fromGridZ(this.minGridZ, 0), fromGridX(i, 9), fromGridZ(i4, 9)));
            final int i7 = gridY(i6 + 12) + 1;
            this.skipSamplingAboveY = fromGridY(i7, 11) - 1;
        }
        
        private int getIndex(final int gridX, final int gridY, final int gridZ) {
            final int i = gridX - this.minGridX;
            final int i2 = gridY - this.minGridY;
            final int i3 = gridZ - this.minGridZ;
            return (i2 * this.gridSizeZ + i3) * this.gridSizeX + i;
        }
        
        @Override
        public BlockState computeSubstance(final DensityFunction.FunctionContext context, final double substance) {
            if (substance > 0.0) {
                this.shouldScheduleFluidUpdate = false;
                return null;
            }
            final int i = context.blockX();
            final int i2 = context.blockY();
            final int i3 = context.blockZ();
            final FluidStatus fluidStatus = this.globalFluidPicker.computeFluid(i, i2, i3);
            if (i2 > this.skipSamplingAboveY) {
                this.shouldScheduleFluidUpdate = false;
                return fluidStatus.at(i2);
            }
            if (fluidStatus.at(i2).is(Blocks.LAVA)) {
                this.shouldScheduleFluidUpdate = false;
                return SharedConstants.DEBUG_DISABLE_FLUID_GENERATION ? Blocks.AIR.defaultBlockState() : Blocks.LAVA.defaultBlockState();
            }
            final int i4 = gridX(i - 5);
            final int i5 = gridY(i2 + 1);
            final int i6 = gridZ(i3 - 5);
            int i7 = Integer.MAX_VALUE;
            int i8 = Integer.MAX_VALUE;
            int i9 = Integer.MAX_VALUE;
            int i10 = Integer.MAX_VALUE;
            int i11 = 0;
            int i12 = 0;
            int i13 = 0;
            int i14 = 0;
            for (int i15 = 0; i15 <= 1; ++i15) {
                for (int i16 = -1; i16 <= 1; ++i16) {
                    for (int i17 = 0; i17 <= 1; ++i17) {
                        final int i18 = i4 + i15;
                        final int i19 = i5 + i16;
                        final int i20 = i6 + i17;
                        final int index = this.getIndex(i18, i19, i20);
                        final long l = this.aquiferLocationCache[index];
                        long l2;
                        if (l != Long.MAX_VALUE) {
                            l2 = l;
                        }
                        else {
                            final RandomSource randomSource = this.positionalRandomFactory.at(i18, i19, i20);
                            l2 = BlockPos.asLong(fromGridX(i18, randomSource.nextInt(10)), fromGridY(i19, randomSource.nextInt(9)), fromGridZ(i20, randomSource.nextInt(10)));
                            this.aquiferLocationCache[index] = l2;
                        }
                        final int i21 = BlockPos.getX(l2) - i;
                        final int i22 = BlockPos.getY(l2) - i2;
                        final int i23 = BlockPos.getZ(l2) - i3;
                        final int i24 = i21 * i21 + i22 * i22 + i23 * i23;
                        if (i7 >= i24) {
                            i14 = i13;
                            i13 = i12;
                            i12 = i11;
                            i11 = index;
                            i10 = i9;
                            i9 = i8;
                            i8 = i7;
                            i7 = i24;
                        }
                        else if (i8 >= i24) {
                            i14 = i13;
                            i13 = i12;
                            i12 = index;
                            i10 = i9;
                            i9 = i8;
                            i8 = i24;
                        }
                        else if (i9 >= i24) {
                            i14 = i13;
                            i13 = index;
                            i10 = i9;
                            i9 = i24;
                        }
                        else if (i10 >= i24) {
                            i14 = index;
                            i10 = i24;
                        }
                    }
                }
            }
            final FluidStatus aquiferStatus = this.getAquiferStatus(i11);
            final double d = similarity(i7, i8);
            final BlockState blockState = aquiferStatus.at(i2);
            final BlockState blockState2 = SharedConstants.DEBUG_DISABLE_FLUID_GENERATION ? Blocks.AIR.defaultBlockState() : blockState;
            if (d <= 0.0) {
                if (d >= NoiseBasedAquifer.FLOWING_UPDATE_SIMULARITY) {
                    final FluidStatus aquiferStatus2 = this.getAquiferStatus(i12);
                    this.shouldScheduleFluidUpdate = !aquiferStatus.equals(aquiferStatus2);
                }
                else {
                    this.shouldScheduleFluidUpdate = false;
                }
                return blockState2;
            }
            if (blockState.is(Blocks.WATER) && this.globalFluidPicker.computeFluid(i, i2 - 1, i3).at(i2 - 1).is(Blocks.LAVA)) {
                this.shouldScheduleFluidUpdate = true;
                return blockState2;
            }
            final MutableDouble mutableDouble = new MutableDouble(Double.NaN);
            final FluidStatus aquiferStatus3 = this.getAquiferStatus(i12);
            final double d2 = d * this.calculatePressure(context, mutableDouble, aquiferStatus, aquiferStatus3);
            if (substance + d2 > 0.0) {
                this.shouldScheduleFluidUpdate = false;
                return null;
            }
            final FluidStatus aquiferStatus4 = this.getAquiferStatus(i13);
            final double d3 = similarity(i7, i9);
            if (d3 > 0.0) {
                final double d4 = d * d3 * this.calculatePressure(context, mutableDouble, aquiferStatus, aquiferStatus4);
                if (substance + d4 > 0.0) {
                    this.shouldScheduleFluidUpdate = false;
                    return null;
                }
            }
            final double d4 = similarity(i8, i9);
            if (d4 > 0.0) {
                final double d5 = d * d4 * this.calculatePressure(context, mutableDouble, aquiferStatus3, aquiferStatus4);
                if (substance + d5 > 0.0) {
                    this.shouldScheduleFluidUpdate = false;
                    return null;
                }
            }
            final boolean flag = !aquiferStatus.equals(aquiferStatus3);
            final boolean flag2 = d4 >= NoiseBasedAquifer.FLOWING_UPDATE_SIMULARITY && !aquiferStatus3.equals(aquiferStatus4);
            final boolean flag3 = d3 >= NoiseBasedAquifer.FLOWING_UPDATE_SIMULARITY && !aquiferStatus.equals(aquiferStatus4);
            if (!flag && !flag2 && !flag3) {
                this.shouldScheduleFluidUpdate = (d3 >= NoiseBasedAquifer.FLOWING_UPDATE_SIMULARITY && similarity(i7, i10) >= NoiseBasedAquifer.FLOWING_UPDATE_SIMULARITY && !aquiferStatus.equals(this.getAquiferStatus(i14)));
            }
            else {
                this.shouldScheduleFluidUpdate = true;
            }
            return blockState2;
        }
        
        @Override
        public boolean shouldScheduleFluidUpdate() {
            return this.shouldScheduleFluidUpdate;
        }
        
        private static double similarity(final int firstDistance, final int secondDistance) {
            final double d = 25.0;
            return 1.0 - (secondDistance - firstDistance) / 25.0;
        }
        
        private double calculatePressure(final DensityFunction.FunctionContext context, final MutableDouble substance, final FluidStatus firstFluid, final FluidStatus secondFluid) {
            final int i = context.blockY();
            final BlockState blockState = firstFluid.at(i);
            final BlockState blockState2 = secondFluid.at(i);
            if ((blockState.is(Blocks.LAVA) && blockState2.is(Blocks.WATER)) || (blockState.is(Blocks.WATER) && blockState2.is(Blocks.LAVA))) {
                return 2.0;
            }
            final int abs = Math.abs(firstFluid.fluidLevel - secondFluid.fluidLevel);
            if (abs == 0) {
                return 0.0;
            }
            final double d = 0.5 * (firstFluid.fluidLevel + secondFluid.fluidLevel);
            final double d2 = i + 0.5 - d;
            final double d3 = abs / 2.0;
            final double d4 = 0.0;
            final double d5 = 2.5;
            final double d6 = 1.5;
            final double d7 = 3.0;
            final double d8 = 10.0;
            final double d9 = 3.0;
            final double d10 = d3 - Math.abs(d2);
            double d12;
            if (d2 > 0.0) {
                final double d11 = 0.0 + d10;
                if (d11 > 0.0) {
                    d12 = d11 / 1.5;
                }
                else {
                    d12 = d11 / 2.5;
                }
            }
            else {
                final double d11 = 3.0 + d10;
                if (d11 > 0.0) {
                    d12 = d11 / 3.0;
                }
                else {
                    d12 = d11 / 10.0;
                }
            }
            final double d10x = 2.0;
            double d15;
            if (d12 >= -2.0 && d12 <= 2.0) {
                final double d13 = substance.doubleValue();
                if (Double.isNaN(d13)) {
                    final double d14 = this.barrierNoise.compute(context);
                    substance.setValue(d14);
                    d15 = d14;
                }
                else {
                    d15 = d13;
                }
            }
            else {
                d15 = 0.0;
            }
            return 2.0 * (d15 + d12);
        }
        
        private static int gridX(final int x) {
            return x >> 4;
        }
        
        private static int fromGridX(final int gridX, final int offset) {
            return (gridX << 4) + offset;
        }
        
        private static int gridY(final int y) {
            return Math.floorDiv(y, 12);
        }
        
        private static int fromGridY(final int gridY, final int offset) {
            return gridY * 12 + offset;
        }
        
        private static int gridZ(final int z) {
            return z >> 4;
        }
        
        private static int fromGridZ(final int gridZ, final int offset) {
            return (gridZ << 4) + offset;
        }
        
        private FluidStatus getAquiferStatus(final int packedPos) {
            final FluidStatus fluidStatus = this.aquiferCache[packedPos];
            if (fluidStatus != null) {
                return fluidStatus;
            }
            final long l = this.aquiferLocationCache[packedPos];
            final FluidStatus fluidStatus2 = this.computeFluid(BlockPos.getX(l), BlockPos.getY(l), BlockPos.getZ(l));
            return this.aquiferCache[packedPos] = fluidStatus2;
        }
        
        private FluidStatus computeFluid(final int x, final int y, final int z) {
            final FluidStatus fluidStatus = this.globalFluidPicker.computeFluid(x, y, z);
            int i = Integer.MAX_VALUE;
            final int i2 = y + 12;
            final int i3 = y - 12;
            boolean flag = false;
            for (final int[] ints : NoiseBasedAquifer.SURFACE_SAMPLING_OFFSETS_IN_CHUNKS) {
                final int i4 = x + SectionPos.sectionToBlockCoord(ints[0]);
                final int i5 = z + SectionPos.sectionToBlockCoord(ints[1]);
                final int i6 = this.noiseChunk.preliminarySurfaceLevel(i4, i5);
                final int i7 = this.adjustSurfaceLevel(i6);
                final boolean flag2 = ints[0] == 0 && ints[1] == 0;
                if (flag2 && i3 > i7) {
                    return fluidStatus;
                }
                final boolean flag3 = i2 > i7;
                if (flag3 || flag2) {
                    final FluidStatus fluidStatus2 = this.globalFluidPicker.computeFluid(i4, i7, i5);
                    if (!fluidStatus2.at(i7).isAir()) {
                        if (flag2) {
                            flag = true;
                        }
                        if (flag3) {
                            return fluidStatus2;
                        }
                    }
                }
                i = Math.min(i, i6);
            }
            final int i8 = this.computeSurfaceLevel(x, y, z, fluidStatus, i, flag);
            return new FluidStatus(i8, this.computeFluidType(x, y, z, fluidStatus, i8));
        }
        
        private int adjustSurfaceLevel(final int level) {
            return level + 8;
        }
        
        private int computeSurfaceLevel(final int x, final int y, final int z, final FluidStatus fluidStatus, final int maxSurfaceLevel, final boolean fluidPresent) {
            final DensityFunction.SinglePointContext singlePointContext = new DensityFunction.SinglePointContext(x, y, z);
            double d;
            double d2;
            if (OverworldBiomeBuilder.isDeepDarkRegion(this.erosion, this.depth, singlePointContext)) {
                d = -1.0;
                d2 = -1.0;
            }
            else {
                final int i = maxSurfaceLevel + 8 - y;
                final int i2 = 64;
                final double d3 = fluidPresent ? Mth.clampedMap(i, 0.0, 64.0, 1.0, 0.0) : 0.0;
                final double d4 = Mth.clamp(this.fluidLevelFloodednessNoise.compute(singlePointContext), -1.0, 1.0);
                final double d5 = Mth.map(d3, 1.0, 0.0, -0.3, 0.8);
                final double d6 = Mth.map(d3, 1.0, 0.0, -0.8, 0.4);
                d = d4 - d6;
                d2 = d4 - d5;
            }
            int i;
            if (d2 > 0.0) {
                i = fluidStatus.fluidLevel;
            }
            else if (d > 0.0) {
                i = this.computeRandomizedFluidSurfaceLevel(x, y, z, maxSurfaceLevel);
            }
            else {
                i = -32512;
            }
            return i;
        }
        
        private int computeRandomizedFluidSurfaceLevel(final int x, final int y, final int z, final int maxSurfaceLevel) {
            final int i = 16;
            final int i2 = 40;
            final int i3 = Math.floorDiv(x, 16);
            final int i4 = Math.floorDiv(y, 40);
            final int i5 = Math.floorDiv(z, 16);
            final int i6 = i4 * 40 + 20;
            final int i7 = 10;
            final double d = this.fluidLevelSpreadNoise.compute(new DensityFunction.SinglePointContext(i3, i4, i5)) * 10.0;
            final int i8 = Mth.quantize(d, 3);
            final int i9 = i6 + i8;
            return Math.min(maxSurfaceLevel, i9);
        }
        
        private BlockState computeFluidType(final int x, final int y, final int z, final FluidStatus fluidStatus, final int surfaceLevel) {
            BlockState blockState = fluidStatus.fluidType;
            if (surfaceLevel <= -10 && surfaceLevel != -32512 && fluidStatus.fluidType != Blocks.LAVA.defaultBlockState()) {
                final int i = 64;
                final int i2 = 40;
                final int i3 = Math.floorDiv(x, 64);
                final int i4 = Math.floorDiv(y, 40);
                final int i5 = Math.floorDiv(z, 64);
                final double d = this.lavaNoise.compute(new DensityFunction.SinglePointContext(i3, i4, i5));
                if (Math.abs(d) > 0.3) {
                    blockState = Blocks.LAVA.defaultBlockState();
                }
            }
            return blockState;
        }
        
        static {
            FLOWING_UPDATE_SIMULARITY = similarity(Mth.square(10), Mth.square(12));
            SURFACE_SAMPLING_OFFSETS_IN_CHUNKS = new int[][] { { 0, 0 }, { -2, -1 }, { -1, -1 }, { 0, -1 }, { 1, -1 }, { -3, 0 }, { -2, 0 }, { -1, 0 }, { 1, 0 }, { -2, 1 }, { -1, 1 }, { 0, 1 }, { 1, 1 } };
        }
    }
    
    public interface FluidPicker
    {
        FluidStatus computeFluid(final int p0, final int p1, final int p2);
    }
}
