// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.entity.vault.VaultState;
import net.minecraft.world.level.block.state.properties.Property;
import com.mojang.serialization.MapCodec;

public class VaultBlock extends BaseEntityBlock
{
    public static final MapCodec<VaultBlock> CODEC;
    public static final Property<VaultState> STATE;
    public static final EnumProperty<Direction> FACING;
    public static final BooleanProperty OMINOUS;
    
    public MapCodec<VaultBlock> codec() {
        return VaultBlock.CODEC;
    }
    
    public VaultBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(VaultBlock.FACING, Direction.NORTH)).setValue(VaultBlock.STATE, VaultState.INACTIVE)).setValue((Property<Comparable>)VaultBlock.OMINOUS, false));
    }
    
    public InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (!stack.isEmpty() && state.getValue(VaultBlock.STATE) == VaultState.ACTIVE) {
            if (level instanceof final ServerLevel serverLevel) {
                final BlockEntity blockEntity = serverLevel.getBlockEntity(pos);
                if (!(blockEntity instanceof VaultBlockEntity)) {
                    return InteractionResult.TRY_WITH_EMPTY_HAND;
                }
                final VaultBlockEntity vaultBlockEntity = (VaultBlockEntity)blockEntity;
                VaultBlockEntity.Server.tryInsertKey(serverLevel, pos, state, vaultBlockEntity.getConfig(), vaultBlockEntity.getServerData(), vaultBlockEntity.getSharedData(), player, stack);
            }
            return InteractionResult.SUCCESS_SERVER;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new VaultBlockEntity(pos, state);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(VaultBlock.FACING, VaultBlock.STATE, VaultBlock.OMINOUS);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        BlockEntityTicker<T> blockEntityTicker;
        if (level instanceof final ServerLevel serverLevel) {
            blockEntityTicker = BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.VAULT, (level1, pos, state1, blockEntity) -> VaultBlockEntity.Server.tick(serverLevel, pos, state1, blockEntity.getConfig(), blockEntity.getServerData(), blockEntity.getSharedData()));
        }
        else {
            blockEntityTicker = BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.VAULT, (level1, pos, state1, blockEntity) -> VaultBlockEntity.Client.tick(level1, pos, state1, blockEntity.getClientData(), blockEntity.getSharedData()));
        }
        return blockEntityTicker;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(VaultBlock.FACING, context.getHorizontalDirection().getOpposite());
    }
    
    public BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(VaultBlock.FACING, rotation.rotate(state.getValue(VaultBlock.FACING)));
    }
    
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(VaultBlock.FACING)));
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(VaultBlock::new);
        STATE = BlockStateProperties.VAULT_STATE;
        FACING = HorizontalDirectionalBlock.FACING;
        OMINOUS = BlockStateProperties.OMINOUS;
    }
}
