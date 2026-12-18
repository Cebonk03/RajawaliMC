// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class TrialSpawnerBlock extends BaseEntityBlock
{
    public static final MapCodec<TrialSpawnerBlock> CODEC;
    public static final EnumProperty<TrialSpawnerState> STATE;
    public static final BooleanProperty OMINOUS;
    
    public MapCodec<TrialSpawnerBlock> codec() {
        return TrialSpawnerBlock.CODEC;
    }
    
    public TrialSpawnerBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(TrialSpawnerBlock.STATE, TrialSpawnerState.INACTIVE)).setValue((Property<Comparable>)TrialSpawnerBlock.OMINOUS, false));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TrialSpawnerBlock.STATE, TrialSpawnerBlock.OMINOUS);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new TrialSpawnerBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        BlockEntityTicker<T> blockEntityTicker;
        if (level instanceof final ServerLevel serverLevel) {
            blockEntityTicker = BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.TRIAL_SPAWNER, (level1, pos, state1, blockEntity) -> blockEntity.getTrialSpawner().tickServer(serverLevel, pos, state1.getOptionalValue((Property<Boolean>)BlockStateProperties.OMINOUS).orElse((boolean)(0 != 0))));
        }
        else {
            blockEntityTicker = BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.TRIAL_SPAWNER, (level1, pos, state1, blockEntity) -> blockEntity.getTrialSpawner().tickClient(level1, pos, state1.getOptionalValue((Property<Boolean>)BlockStateProperties.OMINOUS).orElse((boolean)(0 != 0))));
        }
        return blockEntityTicker;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(TrialSpawnerBlock::new);
        STATE = BlockStateProperties.TRIAL_SPAWNER_STATE;
        OMINOUS = BlockStateProperties.OMINOUS;
    }
}
