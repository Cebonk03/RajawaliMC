// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public interface SegmentableBlock
{
    public static final int MIN_SEGMENT = 1;
    public static final int MAX_SEGMENT = 4;
    public static final IntegerProperty AMOUNT = BlockStateProperties.SEGMENT_AMOUNT;
    
    default Function<BlockState, VoxelShape> getShapeCalculator(final EnumProperty<Direction> directionProperty, final IntegerProperty amountProperty) {
        final Map<Direction, VoxelShape> map = Shapes.rotateHorizontal(Block.box(0.0, 0.0, 0.0, 8.0, this.getShapeHeight(), 8.0));
        return (Function<BlockState, VoxelShape>)(state -> {
            VoxelShape voxelShape = Shapes.empty();
            Direction direction = state.getValue((Property<Direction>)directionProperty);
            for (int value = state.getValue((Property<Integer>)amountProperty), i = 0; i < value; ++i) {
                voxelShape = Shapes.or(voxelShape, map.get(direction));
                direction = direction.getCounterClockWise();
            }
            return voxelShape.singleEncompassing();
        });
    }
    
    default IntegerProperty getSegmentAmountProperty() {
        return SegmentableBlock.AMOUNT;
    }
    
    default double getShapeHeight() {
        return 1.0;
    }
    
    default boolean canBeReplaced(final BlockState state, final BlockPlaceContext context, final IntegerProperty amountProperty) {
        return !context.isSecondaryUseActive() && context.getItemInHand().is(state.getBlock().asItem()) && state.getValue((Property<Integer>)amountProperty) < 4;
    }
    
    default BlockState getStateForPlacement(final BlockPlaceContext context, final Block block, final IntegerProperty amountProperty, final EnumProperty<Direction> directionProperty) {
        final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
        return blockState.is(block) ? ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)amountProperty, Math.min(4, blockState.getValue((Property<Integer>)amountProperty) + 1)) : ((StateHolder<O, BlockState>)block.defaultBlockState()).setValue(directionProperty, context.getHorizontalDirection().getOpposite());
    }
}
