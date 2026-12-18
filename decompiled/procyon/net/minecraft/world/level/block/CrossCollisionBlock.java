// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.stream.Collector;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import java.util.Iterator;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.Shapes;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.core.Direction;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public abstract class CrossCollisionBlock extends Block implements SimpleWaterloggedBlock
{
    public static final BooleanProperty NORTH;
    public static final BooleanProperty EAST;
    public static final BooleanProperty SOUTH;
    public static final BooleanProperty WEST;
    public static final BooleanProperty WATERLOGGED;
    public static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION;
    private final Function<BlockState, VoxelShape> collisionShapes;
    private final Function<BlockState, VoxelShape> shapes;
    
    protected CrossCollisionBlock(final float nodeWidth, final float extensionWidth, final float nodeHeight, final float extensionHeight, final float collisionHeight, final Properties properties) {
        super(properties);
        this.collisionShapes = this.makeShapes(nodeWidth, collisionHeight, nodeHeight, 0.0f, collisionHeight);
        this.shapes = this.makeShapes(nodeWidth, extensionWidth, nodeHeight, 0.0f, extensionHeight);
    }
    
    @Override
    protected abstract MapCodec<? extends CrossCollisionBlock> codec();
    
    protected Function<BlockState, VoxelShape> makeShapes(final float nodeWidth, final float extensionWidth, final float nodeHeight, final float extensionBottom, final float extensionHeight) {
        final VoxelShape voxelShape = Block.column(nodeWidth, 0.0, extensionWidth);
        final Map<Direction, VoxelShape> map = Shapes.rotateHorizontal(Block.boxZ(nodeHeight, extensionBottom, extensionHeight, 0.0, 8.0));
        return this.getShapeForEachState(state -> {
            VoxelShape voxelShape2 = voxelShape;
            CrossCollisionBlock.PROPERTY_BY_DIRECTION.entrySet().iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final Map.Entry<Direction, BooleanProperty> entry = iterator.next();
                if (state.getValue((Property<Boolean>)entry.getValue())) {
                    voxelShape2 = Shapes.or(voxelShape2, map.get(entry.getKey()));
                }
            }
            return voxelShape2;
        }, (Property<?>[])new Property[] { CrossCollisionBlock.WATERLOGGED });
    }
    
    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return !state.getValue((Property<Boolean>)CrossCollisionBlock.WATERLOGGED);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.collisionShapes.apply(state);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)CrossCollisionBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.SOUTH))).setValue((Property<Comparable>)CrossCollisionBlock.EAST, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.WEST))).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.NORTH))).setValue((Property<Comparable>)CrossCollisionBlock.WEST, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.EAST));
            }
            case COUNTERCLOCKWISE_90: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.EAST))).setValue((Property<Comparable>)CrossCollisionBlock.EAST, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.SOUTH))).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.WEST))).setValue((Property<Comparable>)CrossCollisionBlock.WEST, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.NORTH));
            }
            case CLOCKWISE_90: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.WEST))).setValue((Property<Comparable>)CrossCollisionBlock.EAST, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.NORTH))).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.EAST))).setValue((Property<Comparable>)CrossCollisionBlock.WEST, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.SOUTH));
            }
            default: {
                return state;
            }
        }
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CrossCollisionBlock.NORTH, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.SOUTH))).setValue((Property<Comparable>)CrossCollisionBlock.SOUTH, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.NORTH));
            }
            case FRONT_BACK: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CrossCollisionBlock.EAST, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.WEST))).setValue((Property<Comparable>)CrossCollisionBlock.WEST, (Boolean)state.getValue((Property<V>)CrossCollisionBlock.EAST));
            }
            default: {
                return super.mirror(state, mirror);
            }
        }
    }
    
    static {
        NORTH = PipeBlock.NORTH;
        EAST = PipeBlock.EAST;
        SOUTH = PipeBlock.SOUTH;
        WEST = PipeBlock.WEST;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        PROPERTY_BY_DIRECTION = PipeBlock.PROPERTY_BY_DIRECTION.entrySet().stream().filter(direction -> direction.getKey().getAxis().isHorizontal()).collect((Collector<? super Object, ?, Map<Direction, BooleanProperty>>)Util.toMap());
    }
}
