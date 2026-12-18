// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class MangrovePropaguleBlock extends SaplingBlock implements SimpleWaterloggedBlock
{
    public static final MapCodec<MangrovePropaguleBlock> CODEC;
    public static final IntegerProperty AGE;
    public static final int MAX_AGE = 4;
    private static final int[] SHAPE_MIN_Y;
    private static final VoxelShape[] SHAPE_PER_AGE;
    private static final BooleanProperty WATERLOGGED;
    public static final BooleanProperty HANGING;
    
    @Override
    public MapCodec<MangrovePropaguleBlock> codec() {
        return MangrovePropaguleBlock.CODEC;
    }
    
    public MangrovePropaguleBlock(final TreeGrower treeGrower, final Properties properties) {
        super(treeGrower, properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)SaplingBlock.STAGE, 0)).setValue((Property<Comparable>)MangrovePropaguleBlock.AGE, 0)).setValue((Property<Comparable>)MangrovePropaguleBlock.WATERLOGGED, false)).setValue((Property<Comparable>)MangrovePropaguleBlock.HANGING, false));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SaplingBlock.STAGE).add(MangrovePropaguleBlock.AGE).add(MangrovePropaguleBlock.WATERLOGGED).add(MangrovePropaguleBlock.HANGING);
    }
    
    @Override
    protected boolean mayPlaceOn(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return super.mayPlaceOn(state, level, pos) || state.is(Blocks.CLAY);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final boolean flag = fluidState.getType() == Fluids.WATER;
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.getStateForPlacement(context)).setValue((Property<Comparable>)MangrovePropaguleBlock.WATERLOGGED, flag)).setValue((Property<Comparable>)MangrovePropaguleBlock.AGE, 4);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        final int i = state.getValue((Property<Boolean>)MangrovePropaguleBlock.HANGING) ? state.getValue((Property<Integer>)MangrovePropaguleBlock.AGE) : 4;
        return MangrovePropaguleBlock.SHAPE_PER_AGE[i].move(state.getOffset(pos));
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return isHanging(state) ? level.getBlockState(pos.above()).is(Blocks.MANGROVE_LEAVES) : super.canSurvive(state, level, pos);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)MangrovePropaguleBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return (direction == Direction.UP && !state.canSurvive(level, pos)) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)MangrovePropaguleBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!isHanging(state)) {
            if (random.nextFloat() < level.spigotConfig.saplingModifier / 700.0f) {
                this.advanceTree(level, pos, state, random);
            }
        }
        else if (!isFullyGrown(state)) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)MangrovePropaguleBlock.AGE), 2);
        }
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        return !isHanging(state) || !isFullyGrown(state);
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return isHanging(state) ? (!isFullyGrown(state)) : super.isBonemealSuccess(level, random, pos, state);
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        if (isHanging(state) && !isFullyGrown(state)) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)MangrovePropaguleBlock.AGE), 2);
        }
        else {
            super.performBonemeal(level, random, pos, state);
        }
    }
    
    private static boolean isHanging(final BlockState state) {
        return state.getValue((Property<Boolean>)MangrovePropaguleBlock.HANGING);
    }
    
    private static boolean isFullyGrown(final BlockState state) {
        return state.getValue((Property<Integer>)MangrovePropaguleBlock.AGE) == 4;
    }
    
    public static BlockState createNewHangingPropagule() {
        return createNewHangingPropagule(0);
    }
    
    public static BlockState createNewHangingPropagule(final int age) {
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.MANGROVE_PROPAGULE.defaultBlockState()).setValue((Property<Comparable>)MangrovePropaguleBlock.HANGING, true)).setValue((Property<Comparable>)MangrovePropaguleBlock.AGE, age);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(TreeGrower.CODEC.fieldOf("tree").forGetter(mangrovePropaguleBlock -> mangrovePropaguleBlock.treeGrower), BlockBehaviour.propertiesCodec()).apply(instance, MangrovePropaguleBlock::new));
        AGE = BlockStateProperties.AGE_4;
        SHAPE_MIN_Y = new int[] { 13, 10, 7, 3, 0 };
        SHAPE_PER_AGE = Block.boxes(4, i -> Block.column(2.0, MangrovePropaguleBlock.SHAPE_MIN_Y[i], 16.0));
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        HANGING = BlockStateProperties.HANGING;
    }
}
