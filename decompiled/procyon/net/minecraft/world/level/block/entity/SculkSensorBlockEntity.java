// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block.entity;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.BlockPositionSource;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.storage.ValueOutput;
import java.util.function.Supplier;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.gameevent.GameEventListener;

public class SculkSensorBlockEntity extends BlockEntity implements GameEventListener.Provider<Listener>, VibrationSystem
{
    private static final int DEFAULT_LAST_VIBRATION_FREQUENCY = 0;
    private Data vibrationData;
    private final Listener vibrationListener;
    private final User vibrationUser;
    public int lastVibrationFrequency;
    public Integer rangeOverride;
    protected static final String PAPER_LISTENER_RANGE_NBT_KEY = "Paper.ListenerRange";
    
    protected SculkSensorBlockEntity(final BlockEntityType<?> type, final BlockPos pos, final BlockState blockState) {
        super(type, pos, blockState);
        this.lastVibrationFrequency = 0;
        this.rangeOverride = null;
        this.vibrationUser = this.createVibrationUser();
        this.vibrationData = new Data();
        this.vibrationListener = new Listener(this);
    }
    
    public SculkSensorBlockEntity(final BlockPos pos, final BlockState blockState) {
        this(BlockEntityType.SCULK_SENSOR, pos, blockState);
    }
    
    public User createVibrationUser() {
        return new VibrationUser(this.getBlockPos());
    }
    
    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.lastVibrationFrequency = input.getIntOr("last_vibration_frequency", 0);
        this.vibrationData = input.read("listener", Data.CODEC).orElseGet(Data::new);
        this.rangeOverride = input.getInt("Paper.ListenerRange").orElse(null);
    }
    
    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("last_vibration_frequency", this.lastVibrationFrequency);
        output.store("listener", Data.CODEC, this.vibrationData);
        this.saveRangeOverride(output);
    }
    
    protected void saveRangeOverride(final ValueOutput output) {
        if (this.rangeOverride != null && this.rangeOverride != 8) {
            output.putInt("Paper.ListenerRange", this.rangeOverride);
        }
    }
    
    @Override
    public Data getVibrationData() {
        return this.vibrationData;
    }
    
    @Override
    public User getVibrationUser() {
        return this.vibrationUser;
    }
    
    public int getLastVibrationFrequency() {
        return this.lastVibrationFrequency;
    }
    
    public void setLastVibrationFrequency(final int lastVibrationFrequency) {
        this.lastVibrationFrequency = lastVibrationFrequency;
    }
    
    @Override
    public Listener getListener() {
        return this.vibrationListener;
    }
    
    protected class VibrationUser implements User
    {
        public static final int LISTENER_RANGE = 8;
        protected final BlockPos blockPos;
        private final PositionSource positionSource;
        
        public VibrationUser(final BlockPos blockPos) {
            this.blockPos = blockPos;
            this.positionSource = new BlockPositionSource(blockPos);
        }
        
        @Override
        public int getListenerRadius() {
            if (SculkSensorBlockEntity.this.rangeOverride != null) {
                return SculkSensorBlockEntity.this.rangeOverride;
            }
            return 8;
        }
        
        @Override
        public PositionSource getPositionSource() {
            return this.positionSource;
        }
        
        @Override
        public boolean canTriggerAvoidVibration() {
            return true;
        }
        
        @Override
        public boolean canReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> gameEvent, final GameEvent.Context context) {
            return (!pos.equals(this.blockPos) || (!gameEvent.is(GameEvent.BLOCK_DESTROY) && !gameEvent.is(GameEvent.BLOCK_PLACE))) && VibrationSystem.getGameEventFrequency(gameEvent) != 0 && SculkSensorBlock.canActivate(SculkSensorBlockEntity.this.getBlockState());
        }
        
        @Override
        public void onReceiveVibration(final ServerLevel level, final BlockPos pos, final Holder<GameEvent> gameEvent, final Entity entity, final Entity playerEntity, final float distance) {
            final BlockState blockState = SculkSensorBlockEntity.this.getBlockState();
            if (SculkSensorBlock.canActivate(blockState)) {
                final int gameEventFrequency = VibrationSystem.getGameEventFrequency(gameEvent);
                SculkSensorBlockEntity.this.setLastVibrationFrequency(gameEventFrequency);
                final int redstoneStrengthForDistance = VibrationSystem.getRedstoneStrengthForDistance(distance, this.getListenerRadius());
                final Block block = blockState.getBlock();
                if (block instanceof final SculkSensorBlock sculkSensorBlock) {
                    sculkSensorBlock.activate(entity, level, this.blockPos, blockState, redstoneStrengthForDistance, gameEventFrequency);
                }
            }
        }
        
        @Override
        public void onDataChanged() {
            SculkSensorBlockEntity.this.setChanged();
        }
        
        @Override
        public boolean requiresAdjacentChunksToBeTicking() {
            return true;
        }
    }
}
