// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.CalibratedSculkSensorBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

public class CalibratedSculkSensorBlockEntity extends SculkSensorBlockEntity
{
    public CalibratedSculkSensorBlockEntity(final BlockPos pos, final BlockState blockState) {
        super(BlockEntityType.CALIBRATED_SCULK_SENSOR, pos, blockState);
    }
    
    @Override
    public VibrationSystem.User createVibrationUser() {
        return new VibrationUser(this.getBlockPos());
    }
    
    @Override
    protected void saveRangeOverride(final ValueOutput output) {
        if (super.rangeOverride != null && super.rangeOverride != 16) {
            output.putInt("Paper.ListenerRange", super.rangeOverride);
        }
    }
    
    protected class VibrationUser extends SculkSensorBlockEntity.VibrationUser
    {
        public VibrationUser(final BlockPos blockPos1) {
            super(blockPos1);
        }
        
        @Override
        public int getListenerRadius() {
            if (CalibratedSculkSensorBlockEntity.this.rangeOverride != null) {
                return CalibratedSculkSensorBlockEntity.this.rangeOverride;
            }
            return 16;
        }
        
        @Override
        public boolean canReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> gameEvent, final GameEvent.Context context) {
            final int backSignal = this.getBackSignal(level, super.blockPos, CalibratedSculkSensorBlockEntity.this.getBlockState());
            return (backSignal == 0 || VibrationSystem.getGameEventFrequency(gameEvent) == backSignal) && super.canReceiveVibration(level, pos, gameEvent, context);
        }
        
        private int getBackSignal(final Level level, final BlockPos pos, final BlockState state) {
            final Direction opposite = state.getValue(CalibratedSculkSensorBlock.FACING).getOpposite();
            return level.getSignal(pos.relative(opposite), opposite);
        }
    }
}
