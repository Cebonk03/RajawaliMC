// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.core.Direction;
import java.util.Collection;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelAccessor;

public interface SculkBehaviour
{
    public static final SculkBehaviour DEFAULT = new SculkBehaviour() {
        @Override
        public boolean attemptSpreadVein(final LevelAccessor level, final BlockPos pos, final BlockState state, final Collection<Direction> directions, final boolean markForPostprocessing) {
            if (directions == null) {
                return ((SculkVeinBlock)Blocks.SCULK_VEIN).getSameSpaceSpreader().spreadAll(level.getBlockState(pos), level, pos, markForPostprocessing) > 0L;
            }
            return directions.isEmpty() ? super.attemptSpreadVein(level, pos, state, directions, markForPostprocessing) : ((state.isAir() || state.getFluidState().is(Fluids.WATER)) && SculkVeinBlock.regrow(level, pos, state, directions));
        }
        
        @Override
        public int attemptUseCharge(final SculkSpreader.ChargeCursor cursor, final LevelAccessor level, final BlockPos pos, final RandomSource random, final SculkSpreader spreader, final boolean shouldConvertBlocks) {
            return (cursor.getDecayDelay() > 0) ? cursor.getCharge() : 0;
        }
        
        @Override
        public int updateDecayDelay(final int currentDecayDelay) {
            return Math.max(currentDecayDelay - 1, 0);
        }
    };
    
    default byte getSculkSpreadDelay() {
        return 1;
    }
    
    default void onDischarged(final LevelAccessor level, final BlockState state, final BlockPos pos, final RandomSource random) {
    }
    
    default boolean depositCharge(final LevelAccessor level, final BlockPos pos, final RandomSource random) {
        return false;
    }
    
    default boolean attemptSpreadVein(final LevelAccessor level, final BlockPos pos, final BlockState state, final Collection<Direction> directions, final boolean markForPostprocessing) {
        return ((MultifaceSpreadeableBlock)Blocks.SCULK_VEIN).getSpreader().spreadAll(state, level, pos, markForPostprocessing) > 0L;
    }
    
    default boolean canChangeBlockStateOnSpread() {
        return true;
    }
    
    default int updateDecayDelay(final int currentDecayDelay) {
        return 1;
    }
    
    int attemptUseCharge(final SculkSpreader.ChargeCursor p0, final LevelAccessor p1, final BlockPos p2, final RandomSource p3, final SculkSpreader p4, final boolean p5);
}
