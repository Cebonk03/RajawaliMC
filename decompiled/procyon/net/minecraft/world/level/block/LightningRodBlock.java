// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import org.bukkit.event.Event;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class LightningRodBlock extends RodBlock implements SimpleWaterloggedBlock
{
    public static final MapCodec<LightningRodBlock> CODEC;
    public static final BooleanProperty WATERLOGGED;
    public static final BooleanProperty POWERED;
    private static final int ACTIVATION_TICKS = 8;
    public static final int RANGE = 128;
    private static final int SPARK_CYCLE = 200;
    
    public MapCodec<? extends LightningRodBlock> codec() {
        return LightningRodBlock.CODEC;
    }
    
    public LightningRodBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(DirectionalBlock.FACING, Direction.UP)).setValue((Property<Comparable>)LightningRodBlock.WATERLOGGED, false)).setValue((Property<Comparable>)LightningRodBlock.POWERED, false));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final boolean flag = fluidState.getType() == Fluids.WATER;
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue(DirectionalBlock.FACING, context.getClickedFace())).setValue((Property<Comparable>)LightningRodBlock.WATERLOGGED, flag);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)LightningRodBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)LightningRodBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return state.getValue((Property<Boolean>)LightningRodBlock.POWERED) ? 15 : 0;
    }
    
    @Override
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return (state.getValue((Property<Boolean>)LightningRodBlock.POWERED) && state.getValue(DirectionalBlock.FACING) == direction) ? 15 : 0;
    }
    
    public void onLightningStrike(final BlockState state, final Level level, final BlockPos pos) {
        final boolean powered = state.getValue((Property<Boolean>)LightningRodBlock.POWERED);
        final int old = powered ? 15 : 0;
        final int current = powered ? 0 : 15;
        final BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(CraftBlock.at(level, pos), old, current);
        level.getCraftServer().getPluginManager().callEvent(eventRedstone);
        if (eventRedstone.getNewCurrent() <= 0) {
            return;
        }
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)LightningRodBlock.POWERED, true), 3);
        this.updateNeighbours(state, level, pos);
        level.scheduleTick(pos, this, 8);
        level.levelEvent(3002, pos, state.getValue(DirectionalBlock.FACING).getAxis().ordinal());
    }
    
    private void updateNeighbours(final BlockState state, final Level level, final BlockPos pos) {
        final Direction opposite = state.getValue(DirectionalBlock.FACING).getOpposite();
        level.updateNeighborsAt(pos.relative(opposite), this, ExperimentalRedstoneUtils.initialOrientation(level, opposite, null));
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)LightningRodBlock.POWERED, false), 3);
        this.updateNeighbours(state, level, pos);
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (level.isThundering() && level.random.nextInt(200) <= level.getGameTime() % 200L && pos.getY() == level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) - 1) {
            ParticleUtils.spawnParticlesAlongAxis(state.getValue(DirectionalBlock.FACING).getAxis(), level, pos, 0.125, ParticleTypes.ELECTRIC_SPARK, UniformInt.of(1, 2));
        }
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (state.getValue((Property<Boolean>)LightningRodBlock.POWERED)) {
            this.updateNeighbours(state, level, pos);
        }
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!state.is(oldState.getBlock()) && state.getValue((Property<Boolean>)LightningRodBlock.POWERED) && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, 8);
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DirectionalBlock.FACING, LightningRodBlock.POWERED, LightningRodBlock.WATERLOGGED);
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(LightningRodBlock::new);
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        POWERED = BlockStateProperties.POWERED;
    }
}
