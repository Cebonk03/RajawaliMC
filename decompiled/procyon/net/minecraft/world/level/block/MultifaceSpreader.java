// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.google.common.annotations.VisibleForTesting;
import java.util.Iterator;
import java.util.Optional;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import java.util.Objects;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;

public class MultifaceSpreader
{
    public static final SpreadType[] DEFAULT_SPREAD_ORDER;
    private final SpreadConfig config;
    
    public MultifaceSpreader(final MultifaceBlock config) {
        this(new DefaultSpreaderConfig(config));
    }
    
    public MultifaceSpreader(final SpreadConfig config) {
        this.config = config;
    }
    
    public boolean canSpreadInAnyDirection(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction spreadDirection) {
        for (final Direction face2 : Direction.VALUES) {
            final Direction face = face2;
            final SpreadConfig config = this.config;
            Objects.requireNonNull(config);
            if (this.getSpreadFromFaceTowardDirection(state, level, pos, spreadDirection, face2, config::canSpreadInto).isPresent()) {
                return true;
            }
        }
        return false;
    }
    
    public Optional<SpreadPos> spreadFromRandomFaceTowardRandomDirection(final BlockState state, final LevelAccessor level, final BlockPos pos, final RandomSource random) {
        for (final Direction enumdirection : Direction.allShuffled(random)) {
            if (this.config.canSpreadFrom(state, enumdirection)) {
                final Optional<SpreadPos> spreadResult = this.spreadFromFaceTowardRandomDirection(state, level, pos, enumdirection, random, false);
                if (spreadResult.isPresent()) {
                    return spreadResult;
                }
                continue;
            }
        }
        return Optional.empty();
    }
    
    public long spreadAll(final BlockState state, final LevelAccessor level, final BlockPos pos, final boolean markForPostprocessing) {
        long count = 0L;
        for (final Direction enumdirection : Direction.VALUES) {
            if (this.config.canSpreadFrom(state, enumdirection)) {
                count += this.spreadFromFaceTowardAllDirections(state, level, pos, enumdirection, markForPostprocessing);
            }
        }
        return count;
    }
    
    public Optional<SpreadPos> spreadFromFaceTowardRandomDirection(final BlockState state, final LevelAccessor level, final BlockPos pos, final Direction spreadDirection, final RandomSource random, final boolean markForPostprocessing) {
        for (final Direction enumdirection1 : Direction.allShuffled(random)) {
            final Optional<SpreadPos> spreadResult = this.spreadFromFaceTowardDirection(state, level, pos, spreadDirection, enumdirection1, markForPostprocessing);
            if (spreadResult.isPresent()) {
                return spreadResult;
            }
        }
        return Optional.empty();
    }
    
    private long spreadFromFaceTowardAllDirections(final BlockState state, final LevelAccessor level, final BlockPos pos, final Direction spreadDirection, final boolean markForPostprocessing) {
        long count = 0L;
        for (final Direction enumdirection1 : Direction.VALUES) {
            if (this.spreadFromFaceTowardDirection(state, level, pos, spreadDirection, enumdirection1, markForPostprocessing).isPresent()) {
                ++count;
            }
        }
        return count;
    }
    
    @VisibleForTesting
    public Optional<SpreadPos> spreadFromFaceTowardDirection(final BlockState state, final LevelAccessor level, final BlockPos pos, final Direction spreadDirection, final Direction face, final boolean markForPostprocessing) {
        final SpreadConfig config = this.config;
        Objects.requireNonNull(config);
        return (Optional<SpreadPos>)this.getSpreadFromFaceTowardDirection(state, level, pos, spreadDirection, face, config::canSpreadInto).flatMap(spreadPos -> this.spreadToFace(level, spreadPos, markForPostprocessing));
    }
    
    public Optional<SpreadPos> getSpreadFromFaceTowardDirection(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction spreadDirection, final Direction face, final SpreadPredicate predicate) {
        if (face.getAxis() == spreadDirection.getAxis()) {
            return Optional.empty();
        }
        if (this.config.isOtherBlockValidAsSource(state) || (this.config.hasFace(state, spreadDirection) && !this.config.hasFace(state, face))) {
            for (final SpreadType spreadType : this.config.getSpreadTypes()) {
                final SpreadPos spreadPos = spreadType.getSpreadPos(pos, face, spreadDirection);
                if (predicate.test(level, pos, spreadPos)) {
                    return Optional.of(spreadPos);
                }
            }
            return Optional.empty();
        }
        return Optional.empty();
    }
    
    public Optional<SpreadPos> spreadToFace(final LevelAccessor level, final SpreadPos pos, final boolean markForPostprocessing) {
        final BlockState blockState = level.getBlockState(pos.pos());
        return this.config.placeBlock(level, pos, blockState, markForPostprocessing) ? Optional.of(pos) : Optional.empty();
    }
    
    static {
        DEFAULT_SPREAD_ORDER = new SpreadType[] { SpreadType.SAME_POSITION, SpreadType.SAME_PLANE, SpreadType.WRAP_AROUND };
    }
    
    public static class DefaultSpreaderConfig implements SpreadConfig
    {
        protected MultifaceBlock block;
        
        public DefaultSpreaderConfig(final MultifaceBlock block) {
            this.block = block;
        }
        
        @Override
        public BlockState getStateForPlacement(final BlockState currentState, final BlockGetter level, final BlockPos pos, final Direction lookingDirection) {
            return this.block.getStateForPlacement(currentState, level, pos, lookingDirection);
        }
        
        protected boolean stateCanBeReplaced(final BlockGetter level, final BlockPos pos, final BlockPos spreadPos, final Direction direction, final BlockState state) {
            return state.isAir() || state.is(this.block) || (state.is(Blocks.WATER) && state.getFluidState().isSource());
        }
        
        @Override
        public boolean canSpreadInto(final BlockGetter level, final BlockPos pos, final SpreadPos spreadPos) {
            final BlockState blockState = level.getBlockState(spreadPos.pos());
            return this.stateCanBeReplaced(level, pos, spreadPos.pos(), spreadPos.face(), blockState) && this.block.isValidStateForPlacement(level, blockState, spreadPos.pos(), spreadPos.face());
        }
    }
    
    public interface SpreadConfig
    {
        BlockState getStateForPlacement(final BlockState p0, final BlockGetter p1, final BlockPos p2, final Direction p3);
        
        boolean canSpreadInto(final BlockGetter p0, final BlockPos p1, final SpreadPos p2);
        
        default SpreadType[] getSpreadTypes() {
            return MultifaceSpreader.DEFAULT_SPREAD_ORDER;
        }
        
        default boolean hasFace(final BlockState state, final Direction direction) {
            return MultifaceBlock.hasFace(state, direction);
        }
        
        default boolean isOtherBlockValidAsSource(final BlockState otherBlock) {
            return false;
        }
        
        default boolean canSpreadFrom(final BlockState state, final Direction direction) {
            return this.isOtherBlockValidAsSource(state) || this.hasFace(state, direction);
        }
        
        default boolean placeBlock(final LevelAccessor level, final SpreadPos pos, final BlockState state, final boolean markForPostprocessing) {
            final BlockState stateForPlacement = this.getStateForPlacement(state, level, pos.pos(), pos.face());
            if (stateForPlacement != null) {
                if (markForPostprocessing) {
                    level.getChunk(pos.pos()).markPosForPostprocessing(pos.pos());
                }
                return CraftEventFactory.handleBlockSpreadEvent(level, pos.source(), pos.pos(), stateForPlacement, 2, true);
            }
            return false;
        }
    }
    
    record SpreadPos(BlockPos pos, Direction face, BlockPos source) {}
    
    public enum SpreadType permits MultifaceSpreader$SpreadType$1, MultifaceSpreader$SpreadType$2, MultifaceSpreader$SpreadType$3
    {
        SAME_POSITION {
            @Override
            public SpreadPos getSpreadPos(final BlockPos pos, final Direction face, final Direction spreadDirection) {
                return new SpreadPos(pos, face, pos);
            }
        }, 
        SAME_PLANE {
            @Override
            public SpreadPos getSpreadPos(final BlockPos pos, final Direction face, final Direction spreadDirection) {
                return new SpreadPos(pos.relative(face), spreadDirection, pos);
            }
        }, 
        WRAP_AROUND {
            @Override
            public SpreadPos getSpreadPos(final BlockPos pos, final Direction face, final Direction spreadDirection) {
                return new SpreadPos(pos.relative(face).relative(spreadDirection), face.getOpposite(), pos);
            }
        };
        
        public abstract SpreadPos getSpreadPos(final BlockPos p0, final Direction p1, final Direction p2);
    }
    
    @FunctionalInterface
    public interface SpreadPredicate
    {
        boolean test(final BlockGetter p0, final BlockPos p1, final SpreadPos p2);
    }
}
