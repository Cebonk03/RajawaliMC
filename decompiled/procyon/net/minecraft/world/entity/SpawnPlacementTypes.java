// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.entity;

import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.tags.FluidTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;

public interface SpawnPlacementTypes
{
    public static final SpawnPlacementType NO_RESTRICTIONS = (level, pos, entityType) -> true;
    public static final SpawnPlacementType IN_WATER = (level, pos, entityType) -> {
        if (entityType != null && level.getWorldBorder().isWithinBounds(pos)) {
            final boolean b;
            if (level.getFluidState(pos).is(FluidTags.WATER)) {
                final BlockPos blockPos2 = pos.above();
                final BlockPos blockPos4;
                if (!level.getBlockState(blockPos4).isRedstoneConductor(level, blockPos2)) {
                    return b;
                }
            }
            return b;
        }
        else {
            return false;
        }
    };
    public static final SpawnPlacementType IN_LAVA = (level, pos, entityType) -> entityType != null && level.getWorldBorder().isWithinBounds(pos) && level.getFluidState(pos).is(FluidTags.LAVA);
    public static final SpawnPlacementType ON_GROUND = new SpawnPlacementType() {
        @Override
        public boolean isSpawnPositionOk(final LevelReader level, final BlockPos pos, final EntityType<?> entityType) {
            if (entityType != null && level.getWorldBorder().isWithinBounds(pos)) {
                final BlockPos blockPos1 = pos.below();
                final BlockState blockState = level.getBlockState(blockPos1);
                return blockState.isValidSpawn(level, blockPos1, entityType) && this.isValidEmptySpawnBlock(level, pos, entityType) && this.isValidEmptySpawnBlock(level, pos.above(), entityType);
            }
            return false;
        }
        
        private boolean isValidEmptySpawnBlock(final LevelReader level, final BlockPos pos, final EntityType<?> entityType) {
            final BlockState blockState = level.getBlockState(pos);
            return NaturalSpawner.isValidEmptySpawnBlock(level, pos, blockState, blockState.getFluidState(), entityType);
        }
        
        @Override
        public BlockPos adjustSpawnPosition(final LevelReader level, final BlockPos pos) {
            final BlockPos blockPos = pos.below();
            return level.getBlockState(blockPos).isPathfindable(PathComputationType.LAND) ? blockPos : pos;
        }
    };
}
