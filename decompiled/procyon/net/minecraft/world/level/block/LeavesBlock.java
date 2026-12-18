// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.ParticleUtils;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.material.FluidState;
import java.util.OptionalInt;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import org.bukkit.event.Event;
import org.bukkit.event.block.LeavesDecayEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public abstract class LeavesBlock extends Block implements SimpleWaterloggedBlock
{
    public static final int DECAY_DISTANCE = 7;
    public static final IntegerProperty DISTANCE;
    public static final BooleanProperty PERSISTENT;
    public static final BooleanProperty WATERLOGGED;
    protected final float leafParticleChance;
    private static final int TICK_DELAY = 1;
    private static boolean cutoutLeaves;
    
    public abstract MapCodec<? extends LeavesBlock> codec();
    
    public LeavesBlock(final float leafParticleChance, final Properties properties) {
        super(properties);
        this.leafParticleChance = leafParticleChance;
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)LeavesBlock.DISTANCE, 7)).setValue((Property<Comparable>)LeavesBlock.PERSISTENT, false)).setValue((Property<Comparable>)LeavesBlock.WATERLOGGED, false));
    }
    
    @Override
    protected boolean skipRendering(final BlockState state, final BlockState adjacentState, final Direction direction) {
        return (!LeavesBlock.cutoutLeaves && adjacentState.getBlock() instanceof LeavesBlock) || super.skipRendering(state, adjacentState, direction);
    }
    
    public static void setCutoutLeaves(final boolean cutoutLeaves) {
        LeavesBlock.cutoutLeaves = cutoutLeaves;
    }
    
    @Override
    protected VoxelShape getBlockSupportShape(final BlockState state, final BlockGetter level, final BlockPos pos) {
        return Shapes.empty();
    }
    
    @Override
    protected boolean isRandomlyTicking(final BlockState state) {
        return state.getValue((Property<Integer>)LeavesBlock.DISTANCE) == 7 && !state.getValue((Property<Boolean>)LeavesBlock.PERSISTENT);
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!UniverseConfig.disableLeafDecay && this.decaying(state)) {
            final LeavesDecayEvent event = new LeavesDecayEvent(CraftBlock.at(level, pos));
            level.getCraftServer().getPluginManager().callEvent(event);
            if (event.isCancelled() || !level.getBlockState(pos).is(this)) {
                return;
            }
            Block.dropResources(state, level, pos);
            level.removeBlock(pos, false);
        }
    }
    
    protected boolean decaying(final BlockState state) {
        return !state.getValue((Property<Boolean>)LeavesBlock.PERSISTENT) && state.getValue((Property<Integer>)LeavesBlock.DISTANCE) == 7;
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        int newValue = 7;
        final int oldValue = state.getValue((Property<Integer>)LeavesBlock.DISTANCE);
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final Direction direction : Direction.VALUES) {
            mutableBlockPos.setWithOffset(pos, direction);
            newValue = Math.min(newValue, getDistanceAt(level.getBlockState(mutableBlockPos)) + 1);
            if (newValue == 1) {
                break;
            }
        }
        if (newValue != oldValue) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)LeavesBlock.DISTANCE, newValue), 3);
        }
    }
    
    @Override
    protected int getLightBlock(final BlockState state) {
        return 1;
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)LeavesBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        final int i = getDistanceAt(neighborState) + 1;
        if (i != 1 || state.getValue((Property<Integer>)LeavesBlock.DISTANCE) != i) {
            scheduledTickAccess.scheduleTick(pos, this, 1);
        }
        return state;
    }
    
    private static BlockState updateDistance(final BlockState state, final LevelAccessor level, final BlockPos pos) {
        int i = 7;
        final BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        for (final Direction direction : Direction.VALUES) {
            mutableBlockPos.setWithOffset(pos, direction);
            i = Math.min(i, getDistanceAt(level.getBlockState(mutableBlockPos)) + 1);
            if (i == 1) {
                break;
            }
        }
        return ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)LeavesBlock.DISTANCE, i);
    }
    
    private static int getDistanceAt(final BlockState neighbor) {
        return neighbor.is(BlockTags.LOGS) ? 0 : (neighbor.hasProperty(LeavesBlock.DISTANCE) ? neighbor.getValue((Property<Integer>)LeavesBlock.DISTANCE) : 7);
    }
    
    public static OptionalInt getOptionalDistanceAt(final BlockState state) {
        if (state.is(BlockTags.LOGS)) {
            return OptionalInt.of(0);
        }
        return state.hasProperty(LeavesBlock.DISTANCE) ? OptionalInt.of(state.getValue((Property<Integer>)LeavesBlock.DISTANCE)) : OptionalInt.empty();
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)LeavesBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        super.animateTick(state, level, pos, random);
        final BlockPos blockPos = pos.below();
        final BlockState blockState = level.getBlockState(blockPos);
        makeDrippingWaterParticles(level, pos, random, blockState, blockPos);
        this.makeFallingLeavesParticles(level, pos, random, blockState, blockPos);
    }
    
    private static void makeDrippingWaterParticles(final Level level, final BlockPos pos, final RandomSource random, final BlockState blockBelow, final BlockPos belowPos) {
        if (level.isRainingAt(pos.above()) && random.nextInt(15) == 1 && (!blockBelow.canOcclude() || !blockBelow.isFaceSturdy(level, belowPos, Direction.UP))) {
            ParticleUtils.spawnParticleBelow(level, pos, random, ParticleTypes.DRIPPING_WATER);
        }
    }
    
    private void makeFallingLeavesParticles(final Level level, final BlockPos pos, final RandomSource random, final BlockState blockBelow, final BlockPos belowPos) {
        if (random.nextFloat() < this.leafParticleChance && !Block.isFaceFull(blockBelow.getCollisionShape(level, belowPos), Direction.UP)) {
            this.spawnFallingLeavesParticle(level, pos, random);
        }
    }
    
    protected abstract void spawnFallingLeavesParticle(final Level p0, final BlockPos p1, final RandomSource p2);
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LeavesBlock.DISTANCE, LeavesBlock.PERSISTENT, LeavesBlock.WATERLOGGED);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)LeavesBlock.PERSISTENT, true)).setValue((Property<Comparable>)LeavesBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
        return updateDistance(blockState, context.getLevel(), context.getClickedPos());
    }
    
    static {
        DISTANCE = BlockStateProperties.DISTANCE;
        PERSISTENT = BlockStateProperties.PERSISTENT;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        LeavesBlock.cutoutLeaves = true;
    }
}
