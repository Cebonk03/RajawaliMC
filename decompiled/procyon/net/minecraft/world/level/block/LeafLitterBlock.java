// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class LeafLitterBlock extends VegetationBlock implements SegmentableBlock
{
    public static final MapCodec<LeafLitterBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    private final Function<BlockState, VoxelShape> shapes;
    
    public LeafLitterBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(LeafLitterBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)this.getSegmentAmountProperty(), 1));
        this.shapes = this.makeShapes();
    }
    
    private Function<BlockState, VoxelShape> makeShapes() {
        return this.getShapeForEachState(this.getShapeCalculator(LeafLitterBlock.FACING, this.getSegmentAmountProperty()));
    }
    
    @Override
    protected MapCodec<LeafLitterBlock> codec() {
        return LeafLitterBlock.CODEC;
    }
    
    public BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(LeafLitterBlock.FACING, rotation.rotate(state.getValue(LeafLitterBlock.FACING)));
    }
    
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(LeafLitterBlock.FACING)));
    }
    
    public boolean canBeReplaced(final BlockState state, final BlockPlaceContext useContext) {
        return this.canBeReplaced(state, useContext, this.getSegmentAmountProperty()) || super.canBeReplaced(state, useContext);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        return level.getBlockState(blockPos).isFaceSturdy(level, blockPos, Direction.UP);
    }
    
    public VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return this.getStateForPlacement(context, this, this.getSegmentAmountProperty(), LeafLitterBlock.FACING);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LeafLitterBlock.FACING, this.getSegmentAmountProperty());
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(LeafLitterBlock::new);
        FACING = BlockStateProperties.HORIZONTAL_FACING;
    }
}
