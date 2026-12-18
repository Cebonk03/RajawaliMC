// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.foliageplacers;

import net.minecraft.world.level.block.state.StateHolder;
import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.Iterator;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.Products;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.Codec;

public abstract class FoliagePlacer
{
    public static final Codec<FoliagePlacer> CODEC;
    protected final IntProvider radius;
    protected final IntProvider offset;
    
    protected static <P extends FoliagePlacer> Products.P2<RecordCodecBuilder.Mu<P>, IntProvider, IntProvider> foliagePlacerParts(final RecordCodecBuilder.Instance<P> instance) {
        return instance.group((App<RecordCodecBuilder.Mu<P>, IntProvider>)IntProvider.codec(0, 16).fieldOf("radius").forGetter(foliagePlacer -> foliagePlacer.radius), (App<RecordCodecBuilder.Mu<P>, IntProvider>)IntProvider.codec(0, 16).fieldOf("offset").forGetter(foliagePlacer -> foliagePlacer.offset));
    }
    
    public FoliagePlacer(final IntProvider radius, final IntProvider offset) {
        this.radius = radius;
        this.offset = offset;
    }
    
    protected abstract FoliagePlacerType<?> type();
    
    public void createFoliage(final LevelSimulatedReader level, final FoliageSetter blockSetter, final RandomSource random, final TreeConfiguration config, final int maxFreeTreeHeight, final FoliageAttachment attachment, final int foliageHeight, final int foliageRadius) {
        this.createFoliage(level, blockSetter, random, config, maxFreeTreeHeight, attachment, foliageHeight, foliageRadius, this.offset(random));
    }
    
    protected abstract void createFoliage(final LevelSimulatedReader p0, final FoliageSetter p1, final RandomSource p2, final TreeConfiguration p3, final int p4, final FoliageAttachment p5, final int p6, final int p7, final int p8);
    
    public abstract int foliageHeight(final RandomSource p0, final int p1, final TreeConfiguration p2);
    
    public int foliageRadius(final RandomSource random, final int radius) {
        return this.radius.sample(random);
    }
    
    private int offset(final RandomSource random) {
        return this.offset.sample(random);
    }
    
    protected abstract boolean shouldSkipLocation(final RandomSource p0, final int p1, final int p2, final int p3, final int p4, final boolean p5);
    
    protected boolean shouldSkipLocationSigned(final RandomSource random, final int localX, final int localY, final int localZ, final int range, final boolean large) {
        int min;
        int min2;
        if (large) {
            min = Math.min(Math.abs(localX), Math.abs(localX - 1));
            min2 = Math.min(Math.abs(localZ), Math.abs(localZ - 1));
        }
        else {
            min = Math.abs(localX);
            min2 = Math.abs(localZ);
        }
        return this.shouldSkipLocation(random, min, localY, min2, range, large);
    }
    
    protected void placeLeavesRow(final LevelSimulatedReader level, final FoliageSetter foliageSetter, final RandomSource random, final TreeConfiguration treeConfiguration, final BlockPos pos, final int range, final int localY, final boolean large) {
        final int i = large ? 1 : 0;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (int i2 = -range; i2 <= range + i; ++i2) {
            for (int i3 = -range; i3 <= range + i; ++i3) {
                if (!this.shouldSkipLocationSigned(random, i2, localY, i3, range, large)) {
                    mutableBlockPos.setWithOffset(pos, i2, localY, i3);
                    tryPlaceLeaf(level, foliageSetter, random, treeConfiguration, mutableBlockPos);
                }
            }
        }
    }
    
    protected final void placeLeavesRowWithHangingLeavesBelow(final LevelSimulatedReader level, final FoliageSetter foliageSetter, final RandomSource random, final TreeConfiguration treeConfiguration, final BlockPos pos, final int range, final int localY, final boolean large, final float hangingLeavesChance, final float hangingLeavesExtensionChance) {
        this.placeLeavesRow(level, foliageSetter, random, treeConfiguration, pos, range, localY, large);
        final int i = large ? 1 : 0;
        final BlockPos blockPos = pos.below();
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final Direction clockWise = direction.getClockWise();
            final int i2 = (clockWise.getAxisDirection() == Direction.AxisDirection.POSITIVE) ? (range + i) : range;
            mutableBlockPos.setWithOffset(pos, 0, localY - 1, 0).move(clockWise, i2).move(direction, -range);
            int i3 = -range;
            while (i3 < range + i) {
                final boolean isSet = foliageSetter.isSet(mutableBlockPos.move(Direction.UP));
                mutableBlockPos.move(Direction.DOWN);
                if (isSet && tryPlaceExtension(level, foliageSetter, random, treeConfiguration, hangingLeavesChance, blockPos, mutableBlockPos)) {
                    mutableBlockPos.move(Direction.DOWN);
                    tryPlaceExtension(level, foliageSetter, random, treeConfiguration, hangingLeavesExtensionChance, blockPos, mutableBlockPos);
                    mutableBlockPos.move(Direction.UP);
                }
                ++i3;
                mutableBlockPos.move(direction);
            }
        }
    }
    
    private static boolean tryPlaceExtension(final LevelSimulatedReader level, final FoliageSetter foliageSetter, final RandomSource random, final TreeConfiguration treeConfiguration, final float extensionChance, final BlockPos logPos, final BlockPos.MutableBlockPos pos) {
        return pos.distManhattan(logPos) < 7 && random.nextFloat() <= extensionChance && tryPlaceLeaf(level, foliageSetter, random, treeConfiguration, pos);
    }
    
    protected static boolean tryPlaceLeaf(final LevelSimulatedReader level, final FoliageSetter foliageSetter, final RandomSource random, final TreeConfiguration treeConfiguration, final BlockPos pos) {
        final boolean isStateAtPosition = level.isStateAtPosition(pos, blockState -> blockState.getValueOrElse(BlockStateProperties.PERSISTENT, false));
        if (!isStateAtPosition && TreeFeature.validTreePos(level, pos)) {
            BlockState state = treeConfiguration.foliageProvider.getState(random, pos);
            if (state.hasProperty(BlockStateProperties.WATERLOGGED)) {
                state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)BlockStateProperties.WATERLOGGED, level.isFluidAtPosition(pos, fluidState -> fluidState.isSourceOfType(Fluids.WATER)));
            }
            foliageSetter.set(pos, state);
            return true;
        }
        return false;
    }
    
    static {
        CODEC = BuiltInRegistries.FOLIAGE_PLACER_TYPE.byNameCodec().dispatch((Function<? super FoliagePlacer, ? extends FoliagePlacerType<?>>)FoliagePlacer::type, (Function<? super FoliagePlacerType<?>, ? extends MapCodec<? extends FoliagePlacer>>)FoliagePlacerType::codec);
    }
    
    public static final class FoliageAttachment
    {
        private final BlockPos pos;
        private final int radiusOffset;
        private final boolean doubleTrunk;
        
        public FoliageAttachment(final BlockPos pos, final int radiusOffset, final boolean doubleTrunk) {
            this.pos = pos;
            this.radiusOffset = radiusOffset;
            this.doubleTrunk = doubleTrunk;
        }
        
        public BlockPos pos() {
            return this.pos;
        }
        
        public int radiusOffset() {
            return this.radiusOffset;
        }
        
        public boolean doubleTrunk() {
            return this.doubleTrunk;
        }
    }
    
    public interface FoliageSetter
    {
        void set(final BlockPos p0, final BlockState p1);
        
        boolean isSet(final BlockPos p0);
    }
}
