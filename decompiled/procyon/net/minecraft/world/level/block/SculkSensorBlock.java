// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.tags.BlockTags;
import com.google.common.annotations.VisibleForTesting;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import org.bukkit.event.Cancellable;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.bukkit.event.Event;
import org.bukkit.block.Block;
import org.bukkit.event.entity.EntityInteractEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.universeprojects.api.fenix.InteractSource;
import org.bukkit.event.block.Action;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.block.entity.SculkSensorBlockEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class SculkSensorBlock extends BaseEntityBlock implements SimpleWaterloggedBlock
{
    public static final MapCodec<SculkSensorBlock> CODEC;
    public static final int ACTIVE_TICKS = 30;
    public static final int COOLDOWN_TICKS = 10;
    public static final EnumProperty<SculkSensorPhase> PHASE;
    public static final IntegerProperty POWER;
    public static final BooleanProperty WATERLOGGED;
    private static final VoxelShape SHAPE;
    private static final float[] RESONANCE_PITCH_BEND;
    
    public MapCodec<? extends SculkSensorBlock> codec() {
        return SculkSensorBlock.CODEC;
    }
    
    public SculkSensorBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(SculkSensorBlock.PHASE, SculkSensorPhase.INACTIVE)).setValue((Property<Comparable>)SculkSensorBlock.POWER, 0)).setValue((Property<Comparable>)SculkSensorBlock.WATERLOGGED, false));
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockPos clickedPos = context.getClickedPos();
        final FluidState fluidState = context.getLevel().getFluidState(clickedPos);
        return ((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)SculkSensorBlock.WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)SculkSensorBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (getPhase(state) != SculkSensorPhase.ACTIVE) {
            if (getPhase(state) == SculkSensorPhase.COOLDOWN) {
                level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue(SculkSensorBlock.PHASE, SculkSensorPhase.INACTIVE), 3);
                if (!state.getValue((Property<Boolean>)SculkSensorBlock.WATERLOGGED)) {
                    level.playSound(null, pos, SoundEvents.SCULK_CLICKING_STOP, SoundSource.BLOCKS, 1.0f, level.random.nextFloat() * 0.2f + 0.8f);
                }
            }
        }
        else {
            deactivate(level, pos, state);
        }
    }
    
    @Override
    public void stepOn(final Level level, final BlockPos pos, final BlockState state, final Entity entity) {
        if (!level.isClientSide() && canActivate(state) && entity.getType() != EntityType.WARDEN) {
            final BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof final SculkSensorBlockEntity sculkSensorBlockEntity) {
                if (level instanceof final ServerLevel serverLevel) {
                    if (sculkSensorBlockEntity.getVibrationUser().canReceiveVibration(serverLevel, pos, GameEvent.STEP, GameEvent.Context.of(state))) {
                        Cancellable cancellable;
                        if (entity instanceof final Player player) {
                            cancellable = CraftEventFactory.callPlayerInteractEvent(player, Action.PHYSICAL, pos, null, null, null, InteractSource.STEP_ON_SCULK_SENSOR);
                        }
                        else {
                            cancellable = new EntityInteractEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos));
                            level.getCraftServer().getPluginManager().callEvent((Event)cancellable);
                        }
                        if (cancellable.isCancelled()) {
                            return;
                        }
                        sculkSensorBlockEntity.getListener().forceScheduleVibration(serverLevel, GameEvent.STEP, GameEvent.Context.of(entity), entity.position());
                    }
                }
            }
        }
        super.stepOn(level, pos, state, entity);
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!level.isClientSide() && !state.is(oldState.getBlock()) && state.getValue((Property<Integer>)SculkSensorBlock.POWER) > 0 && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SculkSensorBlock.POWER, 0), 18);
        }
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (getPhase(state) == SculkSensorPhase.ACTIVE) {
            updateNeighbours(level, pos, state);
        }
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)SculkSensorBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    private static void updateNeighbours(final Level level, final BlockPos pos, final BlockState state) {
        final Block block = state.getBlock();
        level.updateNeighborsAt(pos, block);
        level.updateNeighborsAt(pos.below(), block);
    }
    
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new SculkSensorBlockEntity(pos, state);
    }
    
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level, final BlockState state, final BlockEntityType<T> blockEntityType) {
        return level.isClientSide() ? null : BaseEntityBlock.createTickerHelper(blockEntityType, BlockEntityType.SCULK_SENSOR, (level1, pos, state1, blockEntity) -> VibrationSystem.Ticker.tick(level1, blockEntity.getVibrationData(), blockEntity.getVibrationUser()));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SculkSensorBlock.SHAPE;
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return state.getValue((Property<Integer>)SculkSensorBlock.POWER);
    }
    
    public int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction direction) {
        return (direction == Direction.UP) ? state.getSignal(level, pos, direction) : 0;
    }
    
    public static SculkSensorPhase getPhase(final BlockState state) {
        return state.getValue(SculkSensorBlock.PHASE);
    }
    
    public static boolean canActivate(final BlockState state) {
        return state.getBlock() instanceof SculkSensorBlock && getPhase(state) == SculkSensorPhase.INACTIVE;
    }
    
    public static void deactivate(final Level level, final BlockPos pos, final BlockState state) {
        final BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(CraftBlock.at(level, pos), state.getValue((Property<Integer>)SculkSensorBlock.POWER), 0);
        level.getCraftServer().getPluginManager().callEvent(eventRedstone);
        if (eventRedstone.getNewCurrent() > 0) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)SculkSensorBlock.POWER, eventRedstone.getNewCurrent()), 3);
            return;
        }
        level.setBlock(pos, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(SculkSensorBlock.PHASE, SculkSensorPhase.COOLDOWN)).setValue((Property<Comparable>)SculkSensorBlock.POWER, 0), 3);
        level.scheduleTick(pos, state.getBlock(), 10);
        updateNeighbours(level, pos, state);
    }
    
    @VisibleForTesting
    public int getActiveTicks() {
        return 30;
    }
    
    public void activate(final Entity entity, final Level level, final BlockPos pos, final BlockState state, int power, final int frequency) {
        final BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(CraftBlock.at(level, pos), state.getValue((Property<Integer>)SculkSensorBlock.POWER), power);
        level.getCraftServer().getPluginManager().callEvent(eventRedstone);
        if (eventRedstone.getNewCurrent() <= 0) {
            return;
        }
        power = eventRedstone.getNewCurrent();
        level.setBlock(pos, ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue(SculkSensorBlock.PHASE, SculkSensorPhase.ACTIVE)).setValue((Property<Comparable>)SculkSensorBlock.POWER, power), 3);
        level.scheduleTick(pos, state.getBlock(), this.getActiveTicks());
        updateNeighbours(level, pos, state);
        tryResonateVibration(entity, level, pos, frequency);
        level.gameEvent(entity, GameEvent.SCULK_SENSOR_TENDRILS_CLICKING, pos);
        if (!state.getValue((Property<Boolean>)SculkSensorBlock.WATERLOGGED)) {
            level.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.SCULK_CLICKING, SoundSource.BLOCKS, 1.0f, level.random.nextFloat() * 0.2f + 0.8f);
        }
    }
    
    public static void tryResonateVibration(final Entity entity, final Level level, final BlockPos pos, final int frequency) {
        for (final Direction direction : Direction.VALUES) {
            final BlockPos blockPos = pos.relative(direction);
            final BlockState blockState = level.getBlockState(blockPos);
            if (blockState.is(BlockTags.VIBRATION_RESONATORS)) {
                level.gameEvent(VibrationSystem.getResonanceEventByFrequency(frequency), blockPos, GameEvent.Context.of(entity, blockState));
                final float f = SculkSensorBlock.RESONANCE_PITCH_BEND[frequency];
                level.playSound(null, blockPos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0f, f);
            }
        }
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (getPhase(state) == SculkSensorPhase.ACTIVE) {
            final Direction random2 = Direction.getRandom(random);
            if (random2 != Direction.UP && random2 != Direction.DOWN) {
                final double d = pos.getX() + 0.5 + ((random2.getStepX() == 0) ? (0.5 - random.nextDouble()) : (random2.getStepX() * 0.6));
                final double d2 = pos.getY() + 0.25;
                final double d3 = pos.getZ() + 0.5 + ((random2.getStepZ() == 0) ? (0.5 - random.nextDouble()) : (random2.getStepZ() * 0.6));
                final double d4 = random.nextFloat() * 0.04;
                level.addParticle(DustColorTransitionOptions.SCULK_TO_REDSTONE, d, d2, d3, 0.0, d4, 0.0);
            }
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SculkSensorBlock.PHASE, SculkSensorBlock.POWER, SculkSensorBlock.WATERLOGGED);
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        final BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof final SculkSensorBlockEntity sculkSensorBlockEntity) {
            return (getPhase(state) == SculkSensorPhase.ACTIVE) ? sculkSensorBlockEntity.getLastVibrationFrequency() : 0;
        }
        return 0;
    }
    
    @Override
    protected boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    @Override
    protected boolean useShapeForLightOcclusion(final BlockState state) {
        return true;
    }
    
    @Override
    protected void spawnAfterBreak(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
        super.spawnAfterBreak(state, level, pos, stack, dropExperience);
    }
    
    @Override
    public int getExpDrop(final BlockState state, final ServerLevel level, final BlockPos pos, final ItemStack stack, final boolean dropExperience) {
        if (dropExperience) {
            return this.tryDropExperience(level, pos, stack, ConstantInt.of(5));
        }
        return 0;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(SculkSensorBlock::new);
        PHASE = BlockStateProperties.SCULK_SENSOR_PHASE;
        POWER = BlockStateProperties.POWER;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE = Block.column(16.0, 0.0, 8.0);
        RESONANCE_PITCH_BEND = Util.make(new float[16], pitchBends -> {
            final int[] ints = { 0, 0, 2, 4, 6, 7, 9, 10, 12, 14, 15, 18, 19, 21, 22, 24 };
            for (int i = 0; i < 16; ++i) {
                pitchBends[i] = NoteBlock.getPitchFromNote(ints[i]);
            }
        });
    }
}
