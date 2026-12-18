// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CalibratedSculkSensorBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class CalibratedSculkSensorBlock extends SculkSensorBlock
{
    public static final MapCodec<CalibratedSculkSensorBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    
    @Override
    public MapCodec<CalibratedSculkSensorBlock> codec() {
        return CalibratedSculkSensorBlock.CODEC;
    }
    
    public CalibratedSculkSensorBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(CalibratedSculkSensorBlock.FACING, Direction.NORTH));
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new CalibratedSculkSensorBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return level.isClientSide() ? null : BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.CALIBRATED_SCULK_SENSOR, (level1, pos, state1, blockEntity) -> VibrationSystem.Ticker.tick(level1, blockEntity.getVibrationData(), blockEntity.getVibrationUser()));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)super.getStateForPlacement(context)).setValue(CalibratedSculkSensorBlock.FACING, context.getHorizontalDirection());
    }
    
    public int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return (direction != state.getValue(CalibratedSculkSensorBlock.FACING)) ? super.getSignal(state, level, pos, direction) : 0;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CalibratedSculkSensorBlock.FACING);
    }
    
    public BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(CalibratedSculkSensorBlock.FACING, rotation.rotate(state.getValue(CalibratedSculkSensorBlock.FACING)));
    }
    
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(CalibratedSculkSensorBlock.FACING)));
    }
    
    @Override
    public int getActiveTicks() {
        return 10;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CalibratedSculkSensorBlock::new);
        FACING = BlockStateProperties.HORIZONTAL_FACING;
    }
}
