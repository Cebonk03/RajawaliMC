// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class DoublePlantBlock extends VegetationBlock
{
    public static final MapCodec<DoublePlantBlock> CODEC;
    public static final EnumProperty<DoubleBlockHalf> HALF;
    
    public MapCodec<? extends DoublePlantBlock> codec() {
        return DoublePlantBlock.CODEC;
    }
    
    public DoublePlantBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER));
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        final DoubleBlockHalf doubleBlockHalf = state.getValue(DoublePlantBlock.HALF);
        if (direction.getAxis() != Direction.Axis.Y || doubleBlockHalf == DoubleBlockHalf.LOWER != (direction == Direction.UP) || (neighborState.is(this) && neighborState.getValue(DoublePlantBlock.HALF) != doubleBlockHalf)) {
            return (doubleBlockHalf == DoubleBlockHalf.LOWER && direction == Direction.DOWN && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
        }
        return Blocks.AIR.defaultBlockState();
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockPos clickedPos = context.getClickedPos();
        final Level level = context.getLevel();
        return (clickedPos.getY() < level.getMaxY() && level.getBlockState(clickedPos.above()).canBeReplaced(context)) ? super.getStateForPlacement(context) : null;
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        final BlockPos blockPos = pos.above();
        level.setBlock(blockPos, copyWaterloggedFrom(level, blockPos, ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER)), 3);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        if (state.getValue(DoublePlantBlock.HALF) != DoubleBlockHalf.UPPER) {
            return super.canSurvive(state, level, pos);
        }
        final BlockState blockState = level.getBlockState(pos.below());
        return blockState.is(this) && blockState.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER;
    }
    
    public static void placeAt(final LevelAccessor level, final BlockState state, final BlockPos pos, @UpdateFlags final int flags) {
        final BlockPos blockPos = pos.above();
        level.setBlock(pos, copyWaterloggedFrom(level, pos, ((StateHolder<O, BlockState>)state).setValue(DoublePlantBlock.HALF, DoubleBlockHalf.LOWER)), flags);
        level.setBlock(blockPos, copyWaterloggedFrom(level, blockPos, ((StateHolder<O, BlockState>)state).setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER)), flags);
    }
    
    public static BlockState copyWaterloggedFrom(final LevelReader level, final BlockPos pos, final BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED) ? ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)BlockStateProperties.WATERLOGGED, level.isWaterAt(pos)) : state;
    }
    
    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        if (!level.isClientSide()) {
            if (player.preventsBlockDrops()) {
                preventDropFromBottomPart(level, pos, state, player);
            }
            else {
                Block.dropResources(state, level, pos, null, player, player.getMainHandItem());
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
    
    @Override
    public void playerDestroy(final Level level, final Player player, final BlockPos pos, final BlockState state, final BlockEntity blockEntity, final ItemStack stack, final boolean includeDrops, final boolean dropExp) {
        super.playerDestroy(level, player, pos, Blocks.AIR.defaultBlockState(), blockEntity, stack, includeDrops, dropExp);
    }
    
    protected static void preventDropFromBottomPart(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        if (((ServerLevel)level).hasPhysicsEvent && CraftEventFactory.callBlockPhysicsEvent(level, pos).isCancelled()) {
            return;
        }
        final DoubleBlockHalf doubleBlockHalf = state.getValue(DoublePlantBlock.HALF);
        if (doubleBlockHalf == DoubleBlockHalf.UPPER) {
            final BlockPos blockPos = pos.below();
            final BlockState blockState = level.getBlockState(blockPos);
            if (blockState.is(state.getBlock()) && blockState.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER) {
                final BlockState blockState2 = blockState.getFluidState().is(Fluids.WATER) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
                level.setBlock(blockPos, blockState2, 35);
                level.levelEvent(player, 2001, blockPos, Block.getId(blockState));
            }
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DoublePlantBlock.HALF);
    }
    
    @Override
    protected long getSeed(final BlockState state, final BlockPos pos) {
        return Mth.getSeed(pos.getX(), pos.below((state.getValue(DoublePlantBlock.HALF) != DoubleBlockHalf.LOWER) ? 1 : 0).getY(), pos.getZ());
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(DoublePlantBlock::new);
        HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    }
}
