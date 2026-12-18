// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BlockTags;
import java.util.List;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Inventory;
import java.util.OptionalInt;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundEvents;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.Containers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.SideChainPart;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class ShelfBlock extends BaseEntityBlock implements SelectableSlotContainer, SideChainPartBlock, SimpleWaterloggedBlock
{
    public static final MapCodec<ShelfBlock> CODEC;
    public static final BooleanProperty POWERED;
    public static final EnumProperty<Direction> FACING;
    public static final EnumProperty<SideChainPart> SIDE_CHAIN_PART;
    public static final BooleanProperty WATERLOGGED;
    private static final Map<Direction, VoxelShape> SHAPES;
    
    public MapCodec<ShelfBlock> codec() {
        return ShelfBlock.CODEC;
    }
    
    public ShelfBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(ShelfBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)ShelfBlock.POWERED, false)).setValue(ShelfBlock.SIDE_CHAIN_PART, SideChainPart.UNCONNECTED)).setValue((Property<Comparable>)ShelfBlock.WATERLOGGED, false));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return ShelfBlock.SHAPES.get(state.getValue(ShelfBlock.FACING));
    }
    
    @Override
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return pathComputationType == PathComputationType.WATER && state.getFluidState().is(FluidTags.WATER);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new ShelfBlockEntity(pos, state);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ShelfBlock.FACING, ShelfBlock.POWERED, ShelfBlock.SIDE_CHAIN_PART, ShelfBlock.WATERLOGGED);
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
        this.updateNeighborsAfterPoweringDown(level, pos, state);
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (!level.isClientSide()) {
            final boolean hasNeighborSignal = level.hasNeighborSignal(pos);
            if (state.getValue((Property<Boolean>)ShelfBlock.POWERED) != hasNeighborSignal) {
                if (!CraftEventFactory.callBinaryRedstoneChange(level, pos, hasNeighborSignal)) {
                    return;
                }
                BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)ShelfBlock.POWERED, hasNeighborSignal);
                if (!hasNeighborSignal) {
                    blockState = ((StateHolder<O, BlockState>)blockState).setValue(ShelfBlock.SIDE_CHAIN_PART, SideChainPart.UNCONNECTED);
                }
                level.setBlock(pos, blockState, 3);
                this.playSound(level, pos, hasNeighborSignal ? SoundEvents.SHELF_ACTIVATE : SoundEvents.SHELF_DEACTIVATE);
                level.gameEvent(hasNeighborSignal ? GameEvent.BLOCK_ACTIVATE : GameEvent.BLOCK_DEACTIVATE, pos, GameEvent.Context.of(blockState));
            }
        }
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(ShelfBlock.FACING, context.getHorizontalDirection().getOpposite())).setValue((Property<Comparable>)ShelfBlock.POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()))).setValue((Property<Comparable>)ShelfBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }
    
    public BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(ShelfBlock.FACING, rotation.rotate(state.getValue(ShelfBlock.FACING)));
    }
    
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(ShelfBlock.FACING)));
    }
    
    @Override
    public int getRows() {
        return 1;
    }
    
    @Override
    public int getColumns() {
        return 3;
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final ShelfBlockEntity shelfBlockEntity) {
            if (!hand.equals(InteractionHand.OFF_HAND)) {
                final OptionalInt hitSlot = this.getHitSlot(hitResult, state.getValue(ShelfBlock.FACING));
                if (hitSlot.isEmpty()) {
                    return InteractionResult.PASS;
                }
                final Inventory inventory = player.getInventory();
                if (level.isClientSide()) {
                    return inventory.getSelectedItem().isEmpty() ? InteractionResult.PASS : InteractionResult.SUCCESS;
                }
                if (!state.getValue((Property<Boolean>)ShelfBlock.POWERED)) {
                    final boolean flag = swapSingleItem(stack, player, shelfBlockEntity, hitSlot.getAsInt(), inventory);
                    if (flag) {
                        this.playSound(level, pos, stack.isEmpty() ? SoundEvents.SHELF_TAKE_ITEM : SoundEvents.SHELF_SINGLE_SWAP);
                    }
                    else {
                        if (stack.isEmpty()) {
                            return InteractionResult.PASS;
                        }
                        this.playSound(level, pos, SoundEvents.SHELF_PLACE_ITEM);
                    }
                    return InteractionResult.SUCCESS.heldItemTransformedTo(stack);
                }
                final ItemStack selectedItem = inventory.getSelectedItem();
                final boolean flag2 = this.swapHotbar(level, pos, inventory);
                if (!flag2) {
                    return InteractionResult.CONSUME;
                }
                this.playSound(level, pos, SoundEvents.SHELF_MULTI_SWAP);
                return (selectedItem == inventory.getSelectedItem()) ? InteractionResult.SUCCESS : InteractionResult.SUCCESS.heldItemTransformedTo(inventory.getSelectedItem());
            }
        }
        return InteractionResult.PASS;
    }
    
    private static boolean swapSingleItem(final ItemStack stack, final Player player, final ShelfBlockEntity blockEntity, final int slot, final Inventory inventory) {
        final ItemStack itemStack = blockEntity.swapItemNoUpdate(slot, stack);
        final ItemStack itemStack2 = (player.hasInfiniteMaterials() && itemStack.isEmpty()) ? stack.copy() : itemStack;
        inventory.setItem(inventory.getSelectedSlot(), itemStack2);
        inventory.setChanged();
        blockEntity.setChanged((itemStack2.has(DataComponents.USE_EFFECTS) && !itemStack2.get((DataComponentType<? extends UseEffects>)DataComponents.USE_EFFECTS).interactVibrations()) ? null : GameEvent.ITEM_INTERACT_FINISH);
        return !itemStack.isEmpty();
    }
    
    private boolean swapHotbar(final Level level, final BlockPos pos, final Inventory inventory) {
        final List<BlockPos> allBlocksConnectedTo = this.getAllBlocksConnectedTo(level, pos);
        if (allBlocksConnectedTo.isEmpty()) {
            return false;
        }
        boolean flag = false;
        for (int i = 0; i < allBlocksConnectedTo.size(); ++i) {
            final ShelfBlockEntity shelfBlockEntity = (ShelfBlockEntity)level.getBlockEntity(allBlocksConnectedTo.get(i));
            if (shelfBlockEntity != null) {
                for (int i2 = 0; i2 < shelfBlockEntity.getContainerSize(); ++i2) {
                    final int i3 = 9 - (allBlocksConnectedTo.size() - i) * shelfBlockEntity.getContainerSize() + i2;
                    if (i3 >= 0 && i3 <= inventory.getContainerSize()) {
                        final ItemStack itemStack = inventory.removeItemNoUpdate(i3);
                        final ItemStack itemStack2 = shelfBlockEntity.swapItemNoUpdate(i2, itemStack);
                        if (!itemStack.isEmpty() || !itemStack2.isEmpty()) {
                            inventory.setItem(i3, itemStack2);
                            flag = true;
                        }
                    }
                }
                inventory.setChanged();
                shelfBlockEntity.setChanged(GameEvent.ENTITY_INTERACT);
            }
        }
        return flag;
    }
    
    @Override
    public SideChainPart getSideChainPart(final BlockState state) {
        return state.getValue(ShelfBlock.SIDE_CHAIN_PART);
    }
    
    @Override
    public BlockState setSideChainPart(final BlockState state, final SideChainPart chainPart) {
        return ((StateHolder<O, BlockState>)state).setValue(ShelfBlock.SIDE_CHAIN_PART, chainPart);
    }
    
    @Override
    public Direction getFacing(final BlockState state) {
        return state.getValue(ShelfBlock.FACING);
    }
    
    @Override
    public boolean isConnectable(final BlockState state) {
        return state.is(BlockTags.WOODEN_SHELVES) && state.hasProperty(ShelfBlock.POWERED) && state.getValue((Property<Boolean>)ShelfBlock.POWERED);
    }
    
    @Override
    public int getMaxChainLength() {
        return 3;
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (state.getValue((Property<Boolean>)ShelfBlock.POWERED)) {
            this.updateSelfAndNeighborsOnPoweringUp(level, pos, state, oldState);
        }
        else {
            this.updateNeighborsAfterPoweringDown(level, pos, state);
        }
    }
    
    private void playSound(final LevelAccessor level, final BlockPos pos, final SoundEvent sound) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, 1.0f);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)ShelfBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)ShelfBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        if (level.isClientSide()) {
            return 0;
        }
        if (direction != state.getValue(ShelfBlock.FACING).getOpposite()) {
            return 0;
        }
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final ShelfBlockEntity shelfBlockEntity) {
            final int i = shelfBlockEntity.getItem(0).isEmpty() ? 0 : 1;
            final int i2 = shelfBlockEntity.getItem(1).isEmpty() ? 0 : 1;
            final int i3 = shelfBlockEntity.getItem(2).isEmpty() ? 0 : 1;
            return i | i2 << 1 | i3 << 2;
        }
        return 0;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(ShelfBlock::new);
        POWERED = BlockStateProperties.POWERED;
        FACING = BlockStateProperties.HORIZONTAL_FACING;
        SIDE_CHAIN_PART = BlockStateProperties.SIDE_CHAIN_PART;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPES = Shapes.rotateHorizontal(Shapes.or(Block.box(0.0, 12.0, 11.0, 16.0, 16.0, 13.0), Block.box(0.0, 0.0, 13.0, 16.0, 16.0, 16.0), Block.box(0.0, 0.0, 11.0, 16.0, 4.0, 13.0)));
    }
}
