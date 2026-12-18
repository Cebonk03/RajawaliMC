// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class FlowerBedBlock extends VegetationBlock implements BonemealableBlock, SegmentableBlock
{
    public static final MapCodec<FlowerBedBlock> CODEC;
    public static final EnumProperty<Direction> FACING;
    public static final IntegerProperty AMOUNT;
    private final Function<BlockState, VoxelShape> shapes;
    
    public MapCodec<FlowerBedBlock> codec() {
        return FlowerBedBlock.CODEC;
    }
    
    protected FlowerBedBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(FlowerBedBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)FlowerBedBlock.AMOUNT, 1));
        this.shapes = this.makeShapes();
    }
    
    private Function<BlockState, VoxelShape> makeShapes() {
        return this.getShapeForEachState(this.getShapeCalculator(FlowerBedBlock.FACING, FlowerBedBlock.AMOUNT));
    }
    
    public BlockState rotate(final BlockState state, final Rotation rotation) {
        return ((StateHolder<O, BlockState>)state).setValue(FlowerBedBlock.FACING, rotation.rotate(state.getValue(FlowerBedBlock.FACING)));
    }
    
    public BlockState mirror(final BlockState state, final Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FlowerBedBlock.FACING)));
    }
    
    public boolean canBeReplaced(final BlockState state, final BlockPlaceContext useContext) {
        return this.canBeReplaced(state, useContext, FlowerBedBlock.AMOUNT) || super.canBeReplaced(state, useContext);
    }
    
    public VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    @Override
    public double getShapeHeight() {
        return 3.0;
    }
    
    @Override
    public IntegerProperty getSegmentAmountProperty() {
        return FlowerBedBlock.AMOUNT;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        return this.getStateForPlacement(context, this, FlowerBedBlock.AMOUNT, FlowerBedBlock.FACING);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FlowerBedBlock.FACING, FlowerBedBlock.AMOUNT);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final int amountValue = state.getValue((Property<Integer>)FlowerBedBlock.AMOUNT);
        if (amountValue < 4) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)FlowerBedBlock.AMOUNT, amountValue + 1), 2);
        }
        else {
            Block.popResource(level, pos, new ItemStack(this));
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(FlowerBedBlock::new);
        FACING = BlockStateProperties.HORIZONTAL_FACING;
        AMOUNT = BlockStateProperties.FLOWER_AMOUNT;
    }
}
