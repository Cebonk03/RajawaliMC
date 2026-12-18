// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.ToIntFunction;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class CandleBlock extends AbstractCandleBlock implements SimpleWaterloggedBlock
{
    public static final MapCodec<CandleBlock> CODEC;
    public static final int MIN_CANDLES = 1;
    public static final int MAX_CANDLES = 4;
    public static final IntegerProperty CANDLES;
    public static final BooleanProperty LIT;
    public static final BooleanProperty WATERLOGGED;
    public static final ToIntFunction<BlockState> LIGHT_EMISSION;
    private static final Int2ObjectMap<List<Vec3>> PARTICLE_OFFSETS;
    private static final VoxelShape[] SHAPES;
    
    public MapCodec<CandleBlock> codec() {
        return CandleBlock.CODEC;
    }
    
    public CandleBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)CandleBlock.CANDLES, 1)).setValue((Property<Comparable>)CandleBlock.LIT, false)).setValue((Property<Comparable>)CandleBlock.WATERLOGGED, false));
    }
    
    @Override
    protected InteractionResult useItemOn(final ItemStack stack, final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final BlockHitResult hitResult) {
        if (stack.isEmpty() && player.getAbilities().mayBuild && state.getValue((Property<Boolean>)CandleBlock.LIT)) {
            AbstractCandleBlock.extinguish(player, state, level, pos);
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }
    
    @Override
    protected boolean canBeReplaced(final BlockState state, final BlockPlaceContext useContext) {
        return (!useContext.isSecondaryUseActive() && useContext.getItemInHand().getItem() == this.asItem() && state.getValue((Property<Integer>)CandleBlock.CANDLES) < 4) || super.canBeReplaced(state, useContext);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
        if (blockState.is(this)) {
            return ((StateHolder<O, BlockState>)blockState).cycle((Property<Comparable>)CandleBlock.CANDLES);
        }
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final boolean flag = fluidState.getType() == Fluids.WATER;
        return ((StateHolder<O, BlockState>)super.getStateForPlacement(context)).setValue((Property<Comparable>)CandleBlock.WATERLOGGED, flag);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)CandleBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)CandleBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return CandleBlock.SHAPES[state.getValue((Property<Integer>)CandleBlock.CANDLES) - 1];
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CandleBlock.CANDLES, CandleBlock.LIT, CandleBlock.WATERLOGGED);
    }
    
    @Override
    public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        if (!state.getValue((Property<Boolean>)CandleBlock.WATERLOGGED) && fluidState.getType() == Fluids.WATER) {
            final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)CandleBlock.WATERLOGGED, true);
            if (state.getValue((Property<Boolean>)CandleBlock.LIT)) {
                AbstractCandleBlock.extinguish(null, blockState, level, pos);
            }
            else {
                level.setBlock(pos, blockState, 3);
            }
            level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
            return true;
        }
        return false;
    }
    
    public static boolean canLight(final BlockState state) {
        return state.is(BlockTags.CANDLES, state1 -> state1.hasProperty(CandleBlock.LIT) && state1.hasProperty(CandleBlock.WATERLOGGED)) && !state.getValue((Property<Boolean>)CandleBlock.LIT) && !state.getValue((Property<Boolean>)CandleBlock.WATERLOGGED);
    }
    
    @Override
    protected Iterable<Vec3> getParticleOffsets(final BlockState state) {
        return CandleBlock.PARTICLE_OFFSETS.get((int)state.getValue((Property<Integer>)CandleBlock.CANDLES));
    }
    
    @Override
    protected boolean canBeLit(final BlockState state) {
        return !state.getValue((Property<Boolean>)CandleBlock.WATERLOGGED) && super.canBeLit(state);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(CandleBlock::new);
        CANDLES = BlockStateProperties.CANDLES;
        LIT = AbstractCandleBlock.LIT;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        LIGHT_EMISSION = (state -> state.getValue((Property<Boolean>)CandleBlock.LIT) ? (3 * state.getValue((Property<Integer>)CandleBlock.CANDLES)) : 0);
        PARTICLE_OFFSETS = Util.make(new Int2ObjectOpenHashMap(4), map -> {
            final float f = 0.0625f;
            map.put(1, List.of(new Vec3(8.0, 8.0, 8.0).scale(0.0625)));
            map.put(2, List.of(new Vec3(6.0, 7.0, 8.0).scale(0.0625), new Vec3(10.0, 8.0, 7.0).scale(0.0625)));
            map.put(3, List.of(new Vec3(8.0, 5.0, 10.0).scale(0.0625), new Vec3(6.0, 7.0, 8.0).scale(0.0625), new Vec3(9.0, 8.0, 7.0).scale(0.0625)));
            map.put(4, List.of(new Vec3(7.0, 5.0, 9.0).scale(0.0625), new Vec3(10.0, 7.0, 9.0).scale(0.0625), new Vec3(6.0, 7.0, 6.0).scale(0.0625), new Vec3(9.0, 8.0, 6.0).scale(0.0625)));
            return;
        });
        SHAPES = new VoxelShape[] { Block.column(2.0, 0.0, 6.0), Block.box(5.0, 0.0, 6.0, 11.0, 6.0, 9.0), Block.box(5.0, 0.0, 6.0, 10.0, 6.0, 11.0), Block.box(5.0, 0.0, 5.0, 11.0, 6.0, 10.0) };
    }
}
