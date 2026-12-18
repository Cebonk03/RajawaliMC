// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.pathfinder.PathComputationType;
import java.util.function.Predicate;
import com.google.common.base.Predicates;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.minecraft.world.level.block.state.pattern.BlockPatternBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class EndPortalFrameBlock extends Block
{
    public static final MapCodec<EndPortalFrameBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final BooleanProperty HAS_EYE;
    private static final VoxelShape SHAPE_EMPTY;
    private static final VoxelShape SHAPE_FULL;
    private static BlockPattern portalShape;
    
    public MapCodec<EndPortalFrameBlock> codec() {
        return EndPortalFrameBlock.CODEC;
    }
    
    public EndPortalFrameBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(EndPortalFrameBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, false));
    }
    
    @Override
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return state.getValue((Property<Boolean>)EndPortalFrameBlock.HAS_EYE) ? EndPortalFrameBlock.SHAPE_FULL : EndPortalFrameBlock.SHAPE_EMPTY;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(EndPortalFrameBlock.FACING, context.getHorizontalDirection().getOpposite())).setValue((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, false);
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        return state.getValue((Property<Boolean>)EndPortalFrameBlock.HAS_EYE) ? 15 : 0;
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(EndPortalFrameBlock.FACING, rotation.rotate(state.getValue(EndPortalFrameBlock.FACING)));
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(EndPortalFrameBlock.FACING)));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(EndPortalFrameBlock.FACING, EndPortalFrameBlock.HAS_EYE);
    }
    
    public static BlockPattern getOrCreatePortalShape() {
        if (EndPortalFrameBlock.portalShape == null) {
            EndPortalFrameBlock.portalShape = BlockPatternBuilder.start().aisle("?vvv?", ">???<", ">???<", ">???<", "?^^^?").where('?', BlockInWorld.hasState(BlockStatePredicate.ANY)).where('^', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.END_PORTAL_FRAME).where((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, (Predicate<Object>)Predicates.equalTo(true)).where(EndPortalFrameBlock.FACING, (Predicate<Object>)Predicates.equalTo(Direction.SOUTH)))).where('>', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.END_PORTAL_FRAME).where((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, (Predicate<Object>)Predicates.equalTo(true)).where(EndPortalFrameBlock.FACING, (Predicate<Object>)Predicates.equalTo(Direction.WEST)))).where('v', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.END_PORTAL_FRAME).where((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, (Predicate<Object>)Predicates.equalTo(true)).where(EndPortalFrameBlock.FACING, (Predicate<Object>)Predicates.equalTo(Direction.NORTH)))).where('<', BlockInWorld.hasState(BlockStatePredicate.forBlock(Blocks.END_PORTAL_FRAME).where((Property<Comparable>)EndPortalFrameBlock.HAS_EYE, (Predicate<Object>)Predicates.equalTo(true)).where(EndPortalFrameBlock.FACING, (Predicate<Object>)Predicates.equalTo(Direction.EAST)))).build();
        }
        return EndPortalFrameBlock.portalShape;
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(EndPortalFrameBlock::new);
        FACING = HorizontalDirectionalBlock.FACING;
        HAS_EYE = BlockStateProperties.EYE;
        SHAPE_EMPTY = Block.column(16.0, 0.0, 13.0);
        SHAPE_FULL = Shapes.or(EndPortalFrameBlock.SHAPE_EMPTY, Block.column(8.0, 13.0, 16.0));
    }
}
