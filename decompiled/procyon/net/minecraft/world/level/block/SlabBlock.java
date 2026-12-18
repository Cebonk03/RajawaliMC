// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class SlabBlock extends Block implements SimpleWaterloggedBlock
{
    public static final MapCodec<SlabBlock> CODEC;
    public static final EnumProperty<SlabType> TYPE;
    public static final BooleanProperty WATERLOGGED;
    private static final VoxelShape SHAPE_BOTTOM;
    private static final VoxelShape SHAPE_TOP;
    
    public MapCodec<? extends SlabBlock> codec() {
        return SlabBlock.CODEC;
    }
    
    public SlabBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(SlabBlock.TYPE, SlabType.BOTTOM)).setValue((Property<Comparable>)SlabBlock.WATERLOGGED, false));
    }
    
    @Override
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return state.getValue(SlabBlock.TYPE) != SlabType.DOUBLE;
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SlabBlock.TYPE, SlabBlock.WATERLOGGED);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return switch (state.getValue(SlabBlock.TYPE)) {
            default -> throw new MatchException(null, null);
            case TOP -> SlabBlock.SHAPE_TOP;
            case BOTTOM -> SlabBlock.SHAPE_BOTTOM;
            case DOUBLE -> Shapes.block();
        };
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockPos clickedPos = context.getClickedPos();
        final BlockState blockState = context.getLevel().getBlockState(clickedPos);
        if (blockState.is(this)) {
            return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)blockState).setValue(SlabBlock.TYPE, SlabType.DOUBLE)).setValue((Property<Comparable>)SlabBlock.WATERLOGGED, false);
        }
        final FluidState fluidState = context.getLevel().getFluidState(clickedPos);
        final BlockState blockState2 = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(SlabBlock.TYPE, SlabType.BOTTOM)).setValue((Property<Comparable>)SlabBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
        final Direction clickedFace = context.getClickedFace();
        return (clickedFace != Direction.DOWN && (clickedFace == Direction.UP || context.getClickLocation().y - clickedPos.getY() <= 0.5)) ? blockState2 : ((StateHolder<O, BlockState>)blockState2).setValue(SlabBlock.TYPE, SlabType.TOP);
    }
    
    @Override
    protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext useContext) {
        final ItemStack itemInHand = useContext.getItemInHand();
        final SlabType slabType = state.getValue(SlabBlock.TYPE);
        if (slabType == SlabType.DOUBLE || !itemInHand.is(this.asItem())) {
            return false;
        }
        if (useContext.replacingClickedOnBlock()) {
            final boolean flag = useContext.getClickLocation().y - useContext.getClickedPos().getY() > 0.5;
            final Direction clickedFace = useContext.getClickedFace();
            return (slabType == SlabType.BOTTOM) ? (clickedFace == Direction.UP || (flag && clickedFace.getAxis().isHorizontal())) : (clickedFace == Direction.DOWN || (!flag && clickedFace.getAxis().isHorizontal()));
        }
        return true;
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)SlabBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        return state.getValue(SlabBlock.TYPE) != SlabType.DOUBLE && super.placeLiquid(level, pos, state, fluidState);
    }
    
    @Override
    public boolean canPlaceLiquid(final LivingEntity owner, final BlockGetter level, final BlockPos pos, final BlockState state, final Fluid fluid) {
        return state.getValue(SlabBlock.TYPE) != SlabType.DOUBLE && super.canPlaceLiquid(owner, level, pos, state, fluid);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)SlabBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        switch (pathComputationType) {
            case LAND: {
                return false;
            }
            case WATER: {
                return state.getFluidState().is(FluidTags.WATER);
            }
            case AIR: {
                return false;
            }
            default: {
                return false;
            }
        }
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SlabBlock::new);
        TYPE = BlockStateProperties.SLAB_TYPE;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE_BOTTOM = Block.column(16.0, 0.0, 8.0);
        SHAPE_TOP = Block.column(16.0, 8.0, 16.0);
    }
}
