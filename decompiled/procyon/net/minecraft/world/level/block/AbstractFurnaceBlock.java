// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Containers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public abstract class AbstractFurnaceBlock extends BaseEntityBlock
{
    public static final EnumProperty<Direction> FACING;
    public static final BooleanProperty LIT;
    
    protected AbstractFurnaceBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(AbstractFurnaceBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)AbstractFurnaceBlock.LIT, false));
    }
    
    @Override
    protected abstract MapCodec<? extends AbstractFurnaceBlock> codec();
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            this.openContainer(level, pos, player);
        }
        return InteractionResult.SUCCESS;
    }
    
    protected abstract void openContainer(final Level p0, final BlockPos p1, final Player p2);
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(AbstractFurnaceBlock.FACING, context.getHorizontalDirection().getOpposite());
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(AbstractFurnaceBlock.FACING, rotation.rotate(state.getValue(AbstractFurnaceBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(AbstractFurnaceBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AbstractFurnaceBlock.FACING, AbstractFurnaceBlock.LIT);
    }
    
    protected static <T extends BlockEntity> BlockEntityTicker<T> createFurnaceTicker(final Level level, final BlockEntityType<T> serverType, final BlockEntityType<? extends AbstractFurnaceBlockEntity> clientType) {
        BlockEntityTicker<T> tickerHelper;
        if (level instanceof final ServerLevel serverLevel) {
            tickerHelper = BaseEntityBlock.createTickerHelper(serverType, clientType, (level1, pos, state, blockEntity) -> AbstractFurnaceBlockEntity.serverTick(serverLevel, pos, state, blockEntity));
        }
        else {
            tickerHelper = null;
        }
        return tickerHelper;
    }
    
    static {
        FACING = HorizontalDirectionalBlock.FACING;
        LIT = BlockStateProperties.LIT;
    }
}
