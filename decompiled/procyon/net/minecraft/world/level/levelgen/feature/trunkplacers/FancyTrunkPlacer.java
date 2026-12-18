// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.trunkplacers;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.RotatedPillarBlock;
import java.util.Objects;
import java.util.Iterator;
import com.google.common.collect.Lists;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.function.BiConsumer;
import net.minecraft.world.level.LevelSimulatedReader;
import com.mojang.serialization.MapCodec;

public class FancyTrunkPlacer extends TrunkPlacer
{
    public static final MapCodec<FancyTrunkPlacer> CODEC;
    private static final double TRUNK_HEIGHT_SCALE = 0.618;
    private static final double CLUSTER_DENSITY_MAGIC = 1.382;
    private static final double BRANCH_SLOPE = 0.381;
    private static final double BRANCH_LENGTH_MAGIC = 0.328;
    
    public FancyTrunkPlacer(final int baseHeight, final int heightRandA, final int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }
    
    @Override
    protected TrunkPlacerType<?> type() {
        return TrunkPlacerType.FANCY_TRUNK_PLACER;
    }
    
    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final int freeTreeHeight, final BlockPos pos, final TreeConfiguration config) {
        final int i = 5;
        final int i2 = freeTreeHeight + 2;
        final int floor = Mth.floor(i2 * 0.618);
        TrunkPlacer.setDirtAt(level, blockSetter, random, pos.below(), config);
        final double d = 1.0;
        final int min = Math.min(1, Mth.floor(1.382 + Math.pow(1.0 * i2 / 13.0, 2.0)));
        final int i3 = pos.getY() + floor;
        int i4 = i2 - 5;
        final List<FoliageCoords> list = (List<FoliageCoords>)Lists.newArrayList();
        list.add(new FoliageCoords(pos.above(i4), i3));
        while (i4 >= 0) {
            final float f = treeShape(i2, i4);
            if (f >= 0.0f) {
                for (int i5 = 0; i5 < min; ++i5) {
                    final double d2 = 1.0;
                    final double d3 = 1.0 * f * (random.nextFloat() + 0.328);
                    final double d4 = random.nextFloat() * 2.0f * 3.141592653589793;
                    final double d5 = d3 * Math.sin(d4) + 0.5;
                    final double d6 = d3 * Math.cos(d4) + 0.5;
                    final BlockPos blockPos = pos.offset(Mth.floor(d5), i4 - 1, Mth.floor(d6));
                    final BlockPos blockPos2 = blockPos.above(5);
                    if (this.makeLimb(level, blockSetter, random, blockPos, blockPos2, false, config)) {
                        final int i6 = pos.getX() - blockPos.getX();
                        final int i7 = pos.getZ() - blockPos.getZ();
                        final double d7 = blockPos.getY() - Math.sqrt(i6 * i6 + i7 * i7) * 0.381;
                        final int i8 = (d7 > i3) ? i3 : ((int)d7);
                        final BlockPos blockPos3 = new BlockPos(pos.getX(), i8, pos.getZ());
                        if (this.makeLimb(level, blockSetter, random, blockPos3, blockPos, false, config)) {
                            list.add(new FoliageCoords(blockPos, blockPos3.getY()));
                        }
                    }
                }
            }
            --i4;
        }
        this.makeLimb(level, blockSetter, random, pos, pos.above(floor), true, config);
        this.makeBranches(level, blockSetter, random, i2, pos, list, config);
        final List<FoliagePlacer.FoliageAttachment> list2 = (List<FoliagePlacer.FoliageAttachment>)Lists.newArrayList();
        for (final FoliageCoords foliageCoords : list) {
            if (this.trimBranches(i2, foliageCoords.getBranchBase() - pos.getY())) {
                list2.add(foliageCoords.attachment);
            }
        }
        return list2;
    }
    
    private boolean makeLimb(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final BlockPos basePos, final BlockPos offsetPos, final boolean modifyWorld, final TreeConfiguration config) {
        if (!modifyWorld && Objects.equals(basePos, offsetPos)) {
            return true;
        }
        final BlockPos blockPos = offsetPos.offset(-basePos.getX(), -basePos.getY(), -basePos.getZ());
        final int steps = this.getSteps(blockPos);
        final float f = blockPos.getX() / (float)steps;
        final float f2 = blockPos.getY() / (float)steps;
        final float f3 = blockPos.getZ() / (float)steps;
        for (int i = 0; i <= steps; ++i) {
            final BlockPos blockPos2 = basePos.offset(Mth.floor(0.5f + i * f), Mth.floor(0.5f + i * f2), Mth.floor(0.5f + i * f3));
            if (modifyWorld) {
                this.placeLog(level, blockSetter, random, blockPos2, config, blockState -> ((StateHolder<O, BlockState>)blockState).trySetValue(RotatedPillarBlock.AXIS, this.getLogAxis(basePos, blockPos1)));
            }
            else if (!this.isFree(level, blockPos2)) {
                return false;
            }
        }
        return true;
    }
    
    private int getSteps(final BlockPos pos) {
        final int abs = Mth.abs(pos.getX());
        final int abs2 = Mth.abs(pos.getY());
        final int abs3 = Mth.abs(pos.getZ());
        return Math.max(abs, Math.max(abs2, abs3));
    }
    
    private Direction.Axis getLogAxis(final BlockPos pos, final BlockPos otherPos) {
        Direction.Axis axis = Direction.Axis.Y;
        final int abs = Math.abs(otherPos.getX() - pos.getX());
        final int abs2 = Math.abs(otherPos.getZ() - pos.getZ());
        final int max = Math.max(abs, abs2);
        if (max > 0) {
            if (abs == max) {
                axis = Direction.Axis.X;
            }
            else {
                axis = Direction.Axis.Z;
            }
        }
        return axis;
    }
    
    private boolean trimBranches(final int maxHeight, final int currentHeight) {
        return currentHeight >= maxHeight * 0.2;
    }
    
    private void makeBranches(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final int maxHeight, final BlockPos pos, final List<FoliageCoords> foliageCoords, final TreeConfiguration config) {
        for (final FoliageCoords foliageCoords2 : foliageCoords) {
            final int branchBase = foliageCoords2.getBranchBase();
            final BlockPos blockPos = new BlockPos(pos.getX(), branchBase, pos.getZ());
            if (!blockPos.equals(foliageCoords2.attachment.pos()) && this.trimBranches(maxHeight, branchBase - pos.getY())) {
                this.makeLimb(level, blockSetter, random, blockPos, foliageCoords2.attachment.pos(), true, config);
            }
        }
    }
    
    private static float treeShape(final int height, final int currentY) {
        if (currentY < height * 0.3f) {
            return -1.0f;
        }
        final float f = height / 2.0f;
        final float f2 = f - currentY;
        float squareRoot = Mth.sqrt(f * f - f2 * f2);
        if (f2 == 0.0f) {
            squareRoot = f;
        }
        else if (Math.abs(f2) >= f) {
            return 0.0f;
        }
        return squareRoot * 0.5f;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> TrunkPlacer.trunkPlacerParts((RecordCodecBuilder.Instance<TrunkPlacer>)instance).apply(instance, FancyTrunkPlacer::new));
    }
    
    static class FoliageCoords
    {
        final FoliagePlacer.FoliageAttachment attachment;
        private final int branchBase;
        
        public FoliageCoords(final BlockPos attachmentPos, final int branchBase) {
            this.attachment = new FoliagePlacer.FoliageAttachment(attachmentPos, 0, false);
            this.branchBase = branchBase;
        }
        
        public int getBranchBase() {
            return this.branchBase;
        }
    }
}
