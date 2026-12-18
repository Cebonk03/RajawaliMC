// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature.rootplacers;

import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
import java.util.Iterator;
import java.util.List;
import java.util.Collection;
import net.minecraft.core.Direction;
import com.google.common.collect.Lists;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import java.util.function.BiConsumer;
import net.minecraft.world.level.LevelSimulatedReader;
import java.util.Optional;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.util.valueproviders.IntProvider;
import com.mojang.serialization.MapCodec;

public class MangroveRootPlacer extends RootPlacer
{
    public static final int ROOT_WIDTH_LIMIT = 8;
    public static final int ROOT_LENGTH_LIMIT = 15;
    public static final MapCodec<MangroveRootPlacer> CODEC;
    private final MangroveRootPlacement mangroveRootPlacement;
    
    public MangroveRootPlacer(final IntProvider trunkOffset, final BlockStateProvider rootProvider, final Optional<AboveRootPlacement> aboveRootPlacement, final MangroveRootPlacement mangroveRootPlacement) {
        super(trunkOffset, rootProvider, aboveRootPlacement);
        this.mangroveRootPlacement = mangroveRootPlacement;
    }
    
    @Override
    public boolean placeRoots(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final BlockPos pos, final BlockPos trunkOrigin, final TreeConfiguration treeConfig) {
        final List<BlockPos> list = (List<BlockPos>)Lists.newArrayList();
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        while (mutableBlockPos.getY() < trunkOrigin.getY()) {
            if (!this.canPlaceRoot(level, mutableBlockPos)) {
                return false;
            }
            mutableBlockPos.move(Direction.UP);
        }
        list.add(trunkOrigin.below());
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            final BlockPos blockPos = trunkOrigin.relative(direction);
            final List<BlockPos> list2 = (List<BlockPos>)Lists.newArrayList();
            if (!this.simulateRoots(level, random, blockPos, direction, trunkOrigin, list2, 0)) {
                return false;
            }
            list.addAll(list2);
            list.add(trunkOrigin.relative(direction));
        }
        for (final BlockPos blockPos2 : list) {
            this.placeRoot(level, blockSetter, random, blockPos2, treeConfig);
        }
        return true;
    }
    
    private boolean simulateRoots(final LevelSimulatedReader level, final RandomSource random, final BlockPos pos, final Direction direction, final BlockPos trunkOrigin, final List<BlockPos> roots, final int length) {
        final int maxRootLength = this.mangroveRootPlacement.maxRootLength();
        if (length != maxRootLength && roots.size() <= maxRootLength) {
            for (final BlockPos blockPos : this.potentialRootPositions(pos, direction, random, trunkOrigin)) {
                if (this.canPlaceRoot(level, blockPos)) {
                    roots.add(blockPos);
                    if (!this.simulateRoots(level, random, blockPos, direction, trunkOrigin, roots, length + 1)) {
                        return false;
                    }
                    continue;
                }
            }
            return true;
        }
        return false;
    }
    
    protected List<BlockPos> potentialRootPositions(final BlockPos pos, final Direction direction, final RandomSource random, final BlockPos trunkOrigin) {
        final BlockPos blockPos = pos.below();
        final BlockPos blockPos2 = pos.relative(direction);
        final int i = pos.distManhattan(trunkOrigin);
        final int maxRootWidth = this.mangroveRootPlacement.maxRootWidth();
        final float randomSkewChance = this.mangroveRootPlacement.randomSkewChance();
        if (i > maxRootWidth - 3 && i <= maxRootWidth) {
            return (random.nextFloat() < randomSkewChance) ? List.of(blockPos, blockPos2.below()) : List.of(blockPos);
        }
        if (i > maxRootWidth) {
            return List.of(blockPos);
        }
        if (random.nextFloat() < randomSkewChance) {
            return List.of(blockPos);
        }
        return random.nextBoolean() ? List.of(blockPos2) : List.of(blockPos);
    }
    
    @Override
    protected boolean canPlaceRoot(final LevelSimulatedReader level, final BlockPos pos) {
        return super.canPlaceRoot(level, pos) || level.isStateAtPosition(pos, blockState -> blockState.is(this.mangroveRootPlacement.canGrowThrough()));
    }
    
    @Override
    protected void placeRoot(final LevelSimulatedReader level, final BiConsumer<BlockPos, BlockState> blockSetter, final RandomSource random, final BlockPos pos, final TreeConfiguration treeConfig) {
        if (level.isStateAtPosition(pos, blockState -> blockState.is(this.mangroveRootPlacement.muddyRootsIn()))) {
            final BlockState state = this.mangroveRootPlacement.muddyRootsProvider().getState(random, pos);
            blockSetter.accept(pos, this.getPotentiallyWaterloggedState(level, pos, state));
        }
        else {
            super.placeRoot(level, blockSetter, random, pos, treeConfig);
        }
    }
    
    @Override
    protected RootPlacerType<?> type() {
        return RootPlacerType.MANGROVE_ROOT_PLACER;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> RootPlacer.rootPlacerParts((RecordCodecBuilder.Instance<RootPlacer>)instance).and((App<RecordCodecBuilder.Mu<RootPlacer>, MangroveRootPlacement>)MangroveRootPlacement.CODEC.fieldOf("mangrove_root_placement").forGetter(placement -> placement.mangroveRootPlacement)).apply(instance, MangroveRootPlacer::new));
    }
}
