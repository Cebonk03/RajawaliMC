// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BambooLeaves;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.mojang.serialization.MapCodec;

public class BambooStalkBlock extends Block implements BonemealableBlock
{
    public static final MapCodec<BambooStalkBlock> CODEC;
    private static final VoxelShape SHAPE_SMALL;
    private static final VoxelShape SHAPE_LARGE;
    private static final VoxelShape SHAPE_COLLISION;
    public static final IntegerProperty AGE;
    public static final EnumProperty<BambooLeaves> LEAVES;
    public static final IntegerProperty STAGE;
    public static final int MAX_HEIGHT = 16;
    public static final int STAGE_GROWING = 0;
    public static final int STAGE_DONE_GROWING = 1;
    public static final int AGE_THIN_BAMBOO = 0;
    public static final int AGE_THICK_BAMBOO = 1;
    
    public MapCodec<BambooStalkBlock> codec() {
        return BambooStalkBlock.CODEC;
    }
    
    public BambooStalkBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)BambooStalkBlock.AGE, 0)).setValue(BambooStalkBlock.LEAVES, BambooLeaves.NONE)).setValue((Property<Comparable>)BambooStalkBlock.STAGE, 0));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BambooStalkBlock.AGE, BambooStalkBlock.LEAVES, BambooStalkBlock.STAGE);
    }
    
    @Override
    protected boolean propagatesSkylightDown(final BlockState state) {
        return true;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        final VoxelShape voxelShape = (state.getValue(BambooStalkBlock.LEAVES) == BambooLeaves.LARGE) ? BambooStalkBlock.SHAPE_LARGE : BambooStalkBlock.SHAPE_SMALL;
        return voxelShape.move(state.getOffset(pos));
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return BambooStalkBlock.SHAPE_COLLISION.move(state.getOffset(pos));
    }
    
    @Override
    protected boolean isCollisionShapeFullBlock(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return false;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        if (!fluidState.isEmpty()) {
            return null;
        }
        final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos().below());
        if (!blockState.is(BlockTags.BAMBOO_PLANTABLE_ON)) {
            return null;
        }
        if (blockState.is(Blocks.BAMBOO_SAPLING)) {
            return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)BambooStalkBlock.AGE, 0);
        }
        if (blockState.is(Blocks.BAMBOO)) {
            final int i = (blockState.getValue((Property<Integer>)BambooStalkBlock.AGE) > 0) ? 1 : 0;
            return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)BambooStalkBlock.AGE, i);
        }
        final BlockState blockState2 = context.getLevel().getBlockState(context.getClickedPos().above());
        return blockState2.is(Blocks.BAMBOO) ? ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)BambooStalkBlock.AGE, (Integer)blockState2.getValue((Property<V>)BambooStalkBlock.AGE)) : Blocks.BAMBOO_SAPLING.defaultBlockState();
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return state.getValue((Property<Integer>)BambooStalkBlock.STAGE) == 0;
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Integer>)BambooStalkBlock.STAGE) == 0 && random.nextFloat() < level.spigotConfig.bambooModifier / 300.0f && level.isEmptyBlock(pos.above()) && level.getRawBrightness(pos.above(), 0) >= 9) {
            final int i = this.getHeightBelowUpToMax(level, pos) + 1;
            if (i < level.paperConfig().maxGrowthHeight.bamboo.max) {
                this.growBamboo(state, level, pos, random, i);
            }
        }
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return level.getBlockState(pos.below()).is(BlockTags.BAMBOO_PLANTABLE_ON);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            scheduledTickAccess.scheduleTick(pos, this, 1);
        }
        return (direction == Direction.UP && neighborState.is(Blocks.BAMBOO) && neighborState.getValue((Property<Integer>)BambooStalkBlock.AGE) > state.getValue((Property<Integer>)BambooStalkBlock.AGE)) ? ((StateHolder<O, BlockState>)state).cycle((Property<Comparable>)BambooStalkBlock.AGE) : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        final int heightAboveUpToMax = this.getHeightAboveUpToMax(level, pos);
        final int heightBelowUpToMax = this.getHeightBelowUpToMax(level, pos);
        return heightAboveUpToMax + heightBelowUpToMax + 1 < ((Level)level).paperConfig().maxGrowthHeight.bamboo.max && level.getBlockState(pos.above(heightAboveUpToMax)).getValue((Property<Integer>)BambooStalkBlock.STAGE) != 1;
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        int heightAboveUpToMax = this.getHeightAboveUpToMax(level, pos);
        final int heightBelowUpToMax = this.getHeightBelowUpToMax(level, pos);
        int i = heightAboveUpToMax + heightBelowUpToMax + 1;
        for (int i2 = 1 + random.nextInt(2), i3 = 0; i3 < i2; ++i3) {
            final BlockPos blockPos = pos.above(heightAboveUpToMax);
            final BlockState blockState = level.getBlockState(blockPos);
            if (i >= level.paperConfig().maxGrowthHeight.bamboo.max || !blockState.is(Blocks.BAMBOO) || blockState.getValue((Property<Integer>)BambooStalkBlock.STAGE) == 1 || !level.isEmptyBlock(blockPos.above())) {
                return;
            }
            this.growBamboo(blockState, level, blockPos, random, i);
            ++heightAboveUpToMax;
            ++i;
        }
    }
    
    protected void growBamboo(final BlockState state, final Level level, final BlockPos pos, final RandomSource random, final int age) {
        final BlockState blockState = level.getBlockState(pos.below());
        final BlockPos blockPos = pos.below(2);
        final BlockState blockState2 = level.getBlockState(blockPos);
        BambooLeaves bambooLeaves = BambooLeaves.NONE;
        boolean shouldUpdateOthers = false;
        if (age >= 1) {
            if (!blockState.is(Blocks.BAMBOO) || blockState.getValue(BambooStalkBlock.LEAVES) == BambooLeaves.NONE) {
                bambooLeaves = BambooLeaves.SMALL;
            }
            else if (blockState.is(Blocks.BAMBOO) && blockState.getValue(BambooStalkBlock.LEAVES) != BambooLeaves.NONE) {
                bambooLeaves = BambooLeaves.LARGE;
                if (blockState2.is(Blocks.BAMBOO)) {
                    shouldUpdateOthers = true;
                }
            }
        }
        final int i = (state.getValue((Property<Integer>)BambooStalkBlock.AGE) == 1 || blockState2.is(Blocks.BAMBOO)) ? 1 : 0;
        final int i2 = ((age >= level.paperConfig().maxGrowthHeight.bamboo.min && random.nextFloat() < 0.25f) || age == level.paperConfig().maxGrowthHeight.bamboo.max - 1) ? 1 : 0;
        if (CraftEventFactory.handleBlockSpreadEvent(level, pos, pos.above(), ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)BambooStalkBlock.AGE, i)).setValue(BambooStalkBlock.LEAVES, bambooLeaves)).setValue((Property<Comparable>)BambooStalkBlock.STAGE, i2), 3) && shouldUpdateOthers) {
            level.setBlock(pos.below(), ((StateHolder<O, BlockState>)blockState).setValue(BambooStalkBlock.LEAVES, BambooLeaves.SMALL), 3);
            level.setBlock(blockPos, ((StateHolder<O, BlockState>)blockState2).setValue(BambooStalkBlock.LEAVES, BambooLeaves.NONE), 3);
        }
    }
    
    protected int getHeightAboveUpToMax(final BlockGetter level, final BlockPos pos) {
        int i;
        for (i = 0; i < ((Level)level).paperConfig().maxGrowthHeight.bamboo.max && level.getBlockState(pos.above(i + 1)).is(Blocks.BAMBOO); ++i) {}
        return i;
    }
    
    protected int getHeightBelowUpToMax(final BlockGetter level, final BlockPos pos) {
        int i;
        for (i = 0; i < ((Level)level).paperConfig().maxGrowthHeight.bamboo.max && level.getBlockState(pos.below(i + 1)).is(Blocks.BAMBOO); ++i) {}
        return i;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(BambooStalkBlock::new);
        SHAPE_SMALL = Block.column(6.0, 0.0, 16.0);
        SHAPE_LARGE = Block.column(10.0, 0.0, 16.0);
        SHAPE_COLLISION = Block.column(3.0, 0.0, 16.0);
        AGE = BlockStateProperties.AGE_1;
        LEAVES = BlockStateProperties.BAMBOO_LEAVES;
        STAGE = BlockStateProperties.STAGE;
    }
}
