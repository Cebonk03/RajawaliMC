// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.Containers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.JukeboxPlayable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JukeboxBlockEntity;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class JukeboxBlock extends BaseEntityBlock
{
    public static final MapCodec<JukeboxBlock> CODEC;
    public static final BooleanProperty HAS_RECORD;
    
    public MapCodec<JukeboxBlock> codec() {
        return JukeboxBlock.CODEC;
    }
    
    protected JukeboxBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)JukeboxBlock.HAS_RECORD, false));
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        final TypedEntityData<BlockEntityType<?>> typedEntityData = stack.get((DataComponentType<? extends TypedEntityData<BlockEntityType<?>>>)DataComponents.BLOCK_ENTITY_DATA);
        if (typedEntityData != null && typedEntityData.contains("RecordItem")) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)JukeboxBlock.HAS_RECORD, true), 2);
        }
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (state.getValue((Property<Boolean>)JukeboxBlock.HAS_RECORD)) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final JukeboxBlockEntity jukeboxBlockEntity) {
                jukeboxBlockEntity.popOutTheItem();
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (state.getValue((Property<Boolean>)JukeboxBlock.HAS_RECORD)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        final ItemStack itemInHand = player.getItemInHand(hand);
        final InteractionResult interactionResult = JukeboxPlayable.tryInsertIntoJukebox(level, pos, itemInHand, player);
        return interactionResult.consumesAction() ? interactionResult : InteractionResult.TRY_WITH_EMPTY_HAND;
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new JukeboxBlockEntity(pos, state);
    }
    
    public boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    public int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final JukeboxBlockEntity jukeboxBlockEntity) {
            if (jukeboxBlockEntity.getSongPlayer().isPlaying()) {
                return 15;
            }
        }
        return 0;
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        int comparatorOutput;
        if (blockEntity instanceof final JukeboxBlockEntity jukeboxBlockEntity) {
            comparatorOutput = jukeboxBlockEntity.getComparatorOutput();
        }
        else {
            comparatorOutput = 0;
        }
        return comparatorOutput;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(JukeboxBlock.HAS_RECORD);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return state.getValue((Property<Boolean>)JukeboxBlock.HAS_RECORD) ? BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.JUKEBOX, JukeboxBlockEntity::tick) : null;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(JukeboxBlock::new);
        HAS_RECORD = BlockStateProperties.HAS_RECORD;
    }
}
