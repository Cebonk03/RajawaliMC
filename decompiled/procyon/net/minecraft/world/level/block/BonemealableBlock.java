// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;

public interface BonemealableBlock
{
    boolean isValidBonemealTarget(final LevelReader p0, final BlockPos p1, final BlockState p2);
    
    boolean isBonemealSuccess(final Level p0, final RandomSource p1, final BlockPos p2, final BlockState p3);
    
    void performBonemeal(final ServerLevel p0, final RandomSource p1, final BlockPos p2, final BlockState p3);
    
    default boolean hasSpreadableNeighbourPos(final LevelReader level, final BlockPos pos, final BlockState state) {
        return getSpreadableNeighbourPos(Direction.Plane.HORIZONTAL.stream().toList(), level, pos, state).isPresent();
    }
    
    default Optional<BlockPos> findSpreadableNeighbourPos(final Level level, final BlockPos pos, final BlockState state) {
        return getSpreadableNeighbourPos(Direction.Plane.HORIZONTAL.shuffledCopy(level.random), level, pos, state);
    }
    
    default Optional<BlockPos> getSpreadableNeighbourPos(final List<Direction> directions, final LevelReader level, final BlockPos pos, final BlockState state) {
        for (final Direction direction : directions) {
            final BlockPos blockPos = pos.relative(direction);
            if (level.isEmptyBlock(blockPos) && state.canSurvive(level, blockPos)) {
                return Optional.of(blockPos);
            }
        }
        return Optional.empty();
    }
    
    default BlockPos getParticlePos(final BlockPos pos) {
        return switch (this.getType().ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> pos.above();
            case 1 -> pos;
        };
    }
    
    default Type getType() {
        return Type.GROWER;
    }
    
    public enum Type
    {
        NEIGHBOR_SPREADER, 
        GROWER;
    }
}
