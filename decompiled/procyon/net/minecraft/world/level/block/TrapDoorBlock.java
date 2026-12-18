// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Items;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;
import net.minecraft.world.level.Explosion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class TrapDoorBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock
{
    public static final MapCodec<TrapDoorBlock> CODEC;
    public static final BooleanProperty OPEN;
    public static final EnumProperty<Half> HALF;
    public static final BooleanProperty POWERED;
    public static final BooleanProperty WATERLOGGED;
    private static final Map<Direction, VoxelShape> SHAPES;
    private final BlockSetType type;
    
    public MapCodec<? extends TrapDoorBlock> codec() {
        return TrapDoorBlock.CODEC;
    }
    
    protected TrapDoorBlock(final BlockSetType type, final Properties properties) {
        super(properties.sound(type.soundType()));
        this.type = type;
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)TrapDoorBlock.OPEN, false)).setValue(TrapDoorBlock.HALF, Half.BOTTOM)).setValue((Property<Comparable>)TrapDoorBlock.POWERED, false)).setValue((Property<Comparable>)TrapDoorBlock.WATERLOGGED, false));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return TrapDoorBlock.SHAPES.get(state.getValue((Property<Boolean>)TrapDoorBlock.OPEN) ? state.getValue(HorizontalDirectionalBlock.FACING) : ((state.getValue(TrapDoorBlock.HALF) == Half.TOP) ? Direction.DOWN : Direction.UP));
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        switch (pathComputationType) {
            case LAND: {
                return state.getValue((Property<Boolean>)TrapDoorBlock.OPEN);
            }
            case WATER: {
                return state.getValue((Property<Boolean>)TrapDoorBlock.WATERLOGGED);
            }
            case AIR: {
                return state.getValue((Property<Boolean>)TrapDoorBlock.OPEN);
            }
            default: {
                return false;
            }
        }
    }
    
    @Override
    protected InteractionResult useWithoutItem(final BlockState state, final Level level, final BlockPos pos, final Player player, final BlockHitResult hitResult) {
        if (!this.type.canOpenByHand()) {
            return InteractionResult.PASS;
        }
        this.toggle(state, level, pos, player);
        return InteractionResult.SUCCESS;
    }
    
    @Override
    protected void onExplosionHit(final BlockState state, final ServerLevel level, final BlockPos pos, final Explosion explosion, final BiConsumer<ItemStack, BlockPos> dropConsumer) {
        if (explosion.canTriggerBlocks() && this.type.canOpenByWindCharge() && !state.getValue((Property<Boolean>)TrapDoorBlock.POWERED)) {
            this.toggle(state, level, pos, null);
        }
        super.onExplosionHit(state, level, pos, explosion, dropConsumer);
    }
    
    private void toggle(final BlockState state, final Level level, final BlockPos pos, final Player player) {
        final BlockState blockState = ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)TrapDoorBlock.OPEN);
        level.setBlock(pos, blockState, 2);
        if (blockState.getValue((Property<Boolean>)TrapDoorBlock.WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        this.playSound(player, level, pos, blockState.getValue((Property<Boolean>)TrapDoorBlock.OPEN));
    }
    
    protected void playSound(final Player player, final Level level, final BlockPos pos, final boolean isOpened) {
        level.playSound(player, pos, isOpened ? this.type.trapdoorOpen() : this.type.trapdoorClose(), SoundSource.BLOCKS, 1.0f, level.getRandom().nextFloat() * 0.1f + 0.9f);
        level.gameEvent(player, isOpened ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    }
    
    @Override
    protected void neighborChanged(BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (!level.isClientSide()) {
            boolean hasNeighborSignal = level.hasNeighborSignal(pos);
            if (hasNeighborSignal != state.getValue((Property<Boolean>)TrapDoorBlock.POWERED)) {
                final org.bukkit.block.Block bblock = CraftBlock.at(level, pos);
                final int power = bblock.getBlockPower();
                final int oldPower = state.getValue((Property<Boolean>)TrapDoorBlock.OPEN) ? 15 : 0;
                if ((oldPower == 0 ^ power == 0) || neighborBlock.defaultBlockState().isSignalSource()) {
                    final BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(bblock, oldPower, power);
                    level.getCraftServer().getPluginManager().callEvent(eventRedstone);
                    hasNeighborSignal = (eventRedstone.getNewCurrent() > 0);
                }
                final boolean open = state.getValue((Property<Boolean>)TrapDoorBlock.OPEN) != hasNeighborSignal;
                if (hasNeighborSignal && open) {
                    final BlockPos abovePos = pos.above();
                    final BlockState above = level.getBlockState(abovePos);
                    if (above.getBlock() instanceof RedStoneWireBlock) {
                        level.setBlock(abovePos, Blocks.AIR.defaultBlockState(), 3);
                        Block.popResource(level, abovePos, new ItemStack(Items.REDSTONE));
                        if (level.getBlockState(pos) != state) {
                            return;
                        }
                    }
                }
                if (open) {
                    state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TrapDoorBlock.OPEN, hasNeighborSignal);
                    this.playSound(null, level, pos, hasNeighborSignal);
                }
                level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TrapDoorBlock.POWERED, hasNeighborSignal), 2);
                if (state.getValue((Property<Boolean>)TrapDoorBlock.WATERLOGGED)) {
                    level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
                }
            }
        }
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        BlockState blockState = this.defaultBlockState();
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final Direction clickedFace = context.getClickedFace();
        if (!context.replacingClickedOnBlock() && clickedFace.getAxis().isHorizontal()) {
            blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)blockState).setValue(HorizontalDirectionalBlock.FACING, clickedFace)).setValue(TrapDoorBlock.HALF, (context.getClickLocation().y - context.getClickedPos().getY() > 0.5) ? Half.TOP : Half.BOTTOM);
        }
        else {
            blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)blockState).setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite())).setValue(TrapDoorBlock.HALF, (clickedFace == Direction.UP) ? Half.BOTTOM : Half.TOP);
        }
        if (context.getLevel().hasNeighborSignal(context.getClickedPos())) {
            blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)TrapDoorBlock.OPEN, true)).setValue((Property<Comparable>)TrapDoorBlock.POWERED, true);
        }
        return ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)TrapDoorBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, TrapDoorBlock.OPEN, TrapDoorBlock.HALF, TrapDoorBlock.POWERED, TrapDoorBlock.WATERLOGGED);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)TrapDoorBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)TrapDoorBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    protected BlockSetType getType() {
        return this.type;
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BlockSetType.CODEC.fieldOf("block_set_type").forGetter(trapDoorBlock -> trapDoorBlock.type), BlockBehaviour.propertiesCodec()).apply(instance, TrapDoorBlock::new));
        OPEN = BlockStateProperties.OPEN;
        HALF = BlockStateProperties.HALF;
        POWERED = BlockStateProperties.POWERED;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPES = Shapes.rotateAll(Block.boxZ(16.0, 13.0, 16.0));
    }
}
