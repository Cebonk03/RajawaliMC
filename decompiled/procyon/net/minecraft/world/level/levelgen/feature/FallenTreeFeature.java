// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.levelgen.feature;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.RotatedPillarBlock;
import java.util.function.BiConsumer;
import net.minecraft.world.level.levelgen.feature.treedecorators.TreeDecorator;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import java.util.HashSet;
import net.minecraft.world.level.LevelSimulatedReader;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.configurations.FallenTreeConfiguration;

public class FallenTreeFeature extends Feature<FallenTreeConfiguration>
{
    private static final int STUMP_HEIGHT = 1;
    private static final int STUMP_HEIGHT_PLUS_EMPTY_SPACE = 2;
    private static final int FALLEN_LOG_MAX_FALL_HEIGHT_TO_GROUND = 5;
    private static final int FALLEN_LOG_MAX_GROUND_GAP = 2;
    private static final int FALLEN_LOG_MAX_SPACE_FROM_STUMP = 2;
    
    public FallenTreeFeature(final Codec<FallenTreeConfiguration> codec) {
        super(codec);
    }
    
    @Override
    public boolean place(final FeaturePlaceContext<FallenTreeConfiguration> context) {
        this.placeFallenTree(context.config(), context.origin(), context.level(), context.random());
        return true;
    }
    
    private void placeFallenTree(final FallenTreeConfiguration config, final BlockPos origin, final WorldGenLevel level, final RandomSource random) {
        this.placeStump(config, level, random, origin.mutable());
        final Direction randomDirection = Direction.Plane.HORIZONTAL.getRandomDirection(random);
        final int i = config.logLength.sample(random) - 2;
        final BlockPos.MutableBlockPos mutableBlockPos = origin.relative(randomDirection, 2 + random.nextInt(2)).mutable();
        this.setGroundHeightForFallenLogStartPos(level, mutableBlockPos);
        if (this.canPlaceEntireFallenLog(level, i, mutableBlockPos, randomDirection)) {
            this.placeFallenLog(config, level, random, i, mutableBlockPos, randomDirection);
        }
    }
    
    private void setGroundHeightForFallenLogStartPos(final WorldGenLevel level, final BlockPos.MutableBlockPos pos) {
        pos.move(Direction.UP, 1);
        for (int i = 0; i < 6; ++i) {
            if (this.mayPlaceOn(level, pos)) {
                return;
            }
            pos.move(Direction.DOWN);
        }
    }
    
    private void placeStump(final FallenTreeConfiguration config, final WorldGenLevel level, final RandomSource random, final BlockPos.MutableBlockPos pos) {
        final BlockPos blockPos = this.placeLogBlock(config, level, random, pos, Function.identity());
        this.decorateLogs(level, random, Set.of(blockPos), config.stumpDecorators);
    }
    
    private boolean canPlaceEntireFallenLog(final WorldGenLevel level, final int logLength, final BlockPos.MutableBlockPos pos, final Direction direction) {
        int i = 0;
        for (int i2 = 0; i2 < logLength; ++i2) {
            if (!TreeFeature.validTreePos(level, pos)) {
                return false;
            }
            if (!this.isOverSolidGround(level, pos)) {
                if (++i > 2) {
                    return false;
                }
            }
            else {
                i = 0;
            }
            pos.move(direction);
        }
        pos.move(direction.getOpposite(), logLength);
        return true;
    }
    
    private void placeFallenLog(final FallenTreeConfiguration config, final WorldGenLevel level, final RandomSource random, final int logLength, final BlockPos.MutableBlockPos pos, final Direction direction) {
        final Set<BlockPos> set = new HashSet<BlockPos>();
        for (int i = 0; i < logLength; ++i) {
            set.add(this.placeLogBlock(config, level, random, pos, getSidewaysStateModifier(direction)));
            pos.move(direction);
        }
        this.decorateLogs(level, random, set, config.logDecorators);
    }
    
    private boolean mayPlaceOn(final LevelAccessor level, final BlockPos pos) {
        return TreeFeature.validTreePos(level, pos) && this.isOverSolidGround(level, pos);
    }
    
    private boolean isOverSolidGround(final LevelAccessor level, final BlockPos pos) {
        return level.getBlockState(pos.below()).isFaceSturdy(level, pos, Direction.UP);
    }
    
    private BlockPos placeLogBlock(final FallenTreeConfiguration config, final WorldGenLevel level, final RandomSource random, final BlockPos.MutableBlockPos pos, final Function<BlockState, BlockState> stateModifier) {
        level.setBlock(pos, stateModifier.apply(config.trunkProvider.getState(random, pos)), 3);
        this.markAboveForPostProcessing(level, pos);
        return pos.immutable();
    }
    
    private void decorateLogs(final WorldGenLevel level, final RandomSource random, final Set<BlockPos> logPositions, final List<TreeDecorator> decorators) {
        if (!decorators.isEmpty()) {
            final TreeDecorator.Context context = new TreeDecorator.Context(level, this.getDecorationSetter(level), random, logPositions, Set.of(), Set.of());
            decorators.forEach(decorator -> decorator.place(context));
        }
    }
    
    private BiConsumer<BlockPos, BlockState> getDecorationSetter(final WorldGenLevel level) {
        return (pos, state) -> level.setBlock(pos, state, 19);
    }
    
    private static Function<BlockState, BlockState> getSidewaysStateModifier(final Direction direction) {
        return (Function<BlockState, BlockState>)(state -> ((StateHolder<O, BlockState>)state).trySetValue(RotatedPillarBlock.AXIS, direction.getAxis()));
    }
}
