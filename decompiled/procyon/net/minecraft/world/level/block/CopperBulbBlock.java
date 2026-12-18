// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class CopperBulbBlock extends Block
{
    public static final MapCodec<CopperBulbBlock> CODEC;
    public static final BooleanProperty POWERED;
    public static final BooleanProperty LIT;
    
    @Override
    protected MapCodec<? extends CopperBulbBlock> codec() {
        return CopperBulbBlock.CODEC;
    }
    
    public CopperBulbBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)CopperBulbBlock.LIT, false)).setValue((Property<Comparable>)CopperBulbBlock.POWERED, false));
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (oldState.getBlock() != state.getBlock() && level instanceof ServerLevel) {
            final ServerLevel serverLevel = (ServerLevel)level;
            this.checkAndFlip(state, serverLevel, pos);
        }
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (level instanceof final ServerLevel serverLevel) {
            this.checkAndFlip(state, serverLevel, pos);
        }
    }
    
    public void checkAndFlip(final BlockState state, final ServerLevel level, final BlockPos pos) {
        final boolean hasNeighborSignal = level.hasNeighborSignal(pos);
        if (hasNeighborSignal != state.getValue((Property<Boolean>)CopperBulbBlock.POWERED)) {
            BlockState blockState = state;
            if (!state.getValue((Property<Boolean>)CopperBulbBlock.POWERED)) {
                blockState = ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)CopperBulbBlock.LIT);
                level.playSound(null, pos, ((boolean)blockState.getValue((Property<Boolean>)CopperBulbBlock.LIT)) ? SoundEvents.COPPER_BULB_TURN_ON : SoundEvents.COPPER_BULB_TURN_OFF, SoundSource.BLOCKS);
            }
            level.setBlock(pos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)CopperBulbBlock.POWERED, hasNeighborSignal), 3);
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CopperBulbBlock.LIT, CopperBulbBlock.POWERED);
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return level.getBlockState(pos).getValue((Property<Boolean>)CopperBulbBlock.LIT) ? 15 : 0;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CopperBulbBlock::new);
        POWERED = BlockStateProperties.POWERED;
        LIT = BlockStateProperties.LIT;
    }
}
