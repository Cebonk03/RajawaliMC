// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.phys.Vec3;
import org.bukkit.event.entity.CreatureSpawnEvent;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import com.mojang.serialization.MapCodec;

public class DriedGhastBlock extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock
{
    public static final MapCodec<DriedGhastBlock> CODEC;
    public static final int MAX_HYDRATION_LEVEL = 3;
    public static final IntegerProperty HYDRATION_LEVEL;
    public static final BooleanProperty WATERLOGGED;
    public static final int HYDRATION_TICK_DELAY = 5000;
    private static final VoxelShape SHAPE;
    
    public MapCodec<DriedGhastBlock> codec() {
        return DriedGhastBlock.CODEC;
    }
    
    public DriedGhastBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)).setValue((Property<Comparable>)DriedGhastBlock.HYDRATION_LEVEL, 0)).setValue((Property<Comparable>)DriedGhastBlock.WATERLOGGED, false));
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HorizontalDirectionalBlock.FACING, DriedGhastBlock.HYDRATION_LEVEL, DriedGhastBlock.WATERLOGGED);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (state.getValue((Property<Boolean>)DriedGhastBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    public VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return DriedGhastBlock.SHAPE;
    }
    
    public int getHydrationLevel(final BlockState state) {
        return state.getValue((Property<Integer>)DriedGhastBlock.HYDRATION_LEVEL);
    }
    
    private boolean isReadyToSpawn(final BlockState state) {
        return this.getHydrationLevel(state) == 3;
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)DriedGhastBlock.WATERLOGGED)) {
            this.tickWaterlogged(state, level, pos, random);
        }
        else {
            final int hydrationLevel = this.getHydrationLevel(state);
            if (hydrationLevel > 0) {
                level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DriedGhastBlock.HYDRATION_LEVEL, hydrationLevel - 1), 2);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
            }
        }
    }
    
    private void tickWaterlogged(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (!this.isReadyToSpawn(state)) {
            if (!CraftEventFactory.handleBlockGrowEvent(level, pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DriedGhastBlock.HYDRATION_LEVEL, this.getHydrationLevel(state) + 1), 2)) {
                return;
            }
            level.playSound(null, pos, SoundEvents.DRIED_GHAST_TRANSITION, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
        }
        else {
            if (CraftEventFactory.callBlockFadeEvent(level, pos, state.getFluidState().createLegacyBlock()).isCancelled()) {
                return;
            }
            this.spawnGhastling(level, pos, state);
        }
    }
    
    private void spawnGhastling(final ServerLevel level, final BlockPos pos, final BlockState state) {
        level.removeBlock(pos, false);
        final HappyGhast happyGhast = EntityType.HAPPY_GHAST.create(level, EntitySpawnReason.BREEDING);
        if (happyGhast != null) {
            final Vec3 bottomCenter = pos.getBottomCenter();
            happyGhast.setBaby(true);
            final float yRot = Direction.getYRot(state.getValue(HorizontalDirectionalBlock.FACING));
            happyGhast.setYHeadRot(yRot);
            happyGhast.snapTo(bottomCenter.x(), bottomCenter.y(), bottomCenter.z(), yRot, 0.0f);
            level.addFreshEntity(happyGhast, CreatureSpawnEvent.SpawnReason.REHYDRATION);
            level.playSound(null, happyGhast, SoundEvents.GHASTLING_SPAWN, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
    }
    
    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        final double d = pos.getX() + 0.5;
        final double d2 = pos.getY() + 0.5;
        final double d3 = pos.getZ() + 0.5;
        if (!state.getValue((Property<Boolean>)DriedGhastBlock.WATERLOGGED)) {
            if (random.nextInt(40) == 0 && level.getBlockState(pos.below()).is(BlockTags.TRIGGERS_AMBIENT_DRIED_GHAST_BLOCK_SOUNDS)) {
                level.playLocalSound(d, d2, d3, SoundEvents.DRIED_GHAST_AMBIENT, SoundSource.BLOCKS, 1.0f, 1.0f, false);
            }
            if (random.nextInt(6) == 0) {
                level.addParticle(ParticleTypes.WHITE_SMOKE, d, d2, d3, 0.0, 0.02, 0.0);
            }
        }
        else {
            if (random.nextInt(40) == 0) {
                level.playLocalSound(d, d2, d3, SoundEvents.DRIED_GHAST_AMBIENT_WATER, SoundSource.BLOCKS, 1.0f, 1.0f, false);
            }
            if (random.nextInt(6) == 0) {
                level.addParticle(ParticleTypes.HAPPY_VILLAGER, d + (random.nextFloat() * 2.0f - 1.0f) / 3.0f, d2 + 0.4, d3 + (random.nextFloat() * 2.0f - 1.0f) / 3.0f, 0.0, random.nextFloat(), 0.0);
            }
        }
    }
    
    @Override
    protected void randomTick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if ((state.getValue((Property<Boolean>)DriedGhastBlock.WATERLOGGED) || state.getValue((Property<Integer>)DriedGhastBlock.HYDRATION_LEVEL) > 0) && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, 5000);
        }
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final boolean flag = fluidState.getType() == Fluids.WATER;
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.getStateForPlacement(context)).setValue((Property<Comparable>)DriedGhastBlock.WATERLOGGED, flag)).setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite());
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)DriedGhastBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        if (!state.getValue((Property<Boolean>)BlockStateProperties.WATERLOGGED) && fluidState.getType() == Fluids.WATER) {
            if (!level.isClientSide()) {
                level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)BlockStateProperties.WATERLOGGED, true), 3);
                level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
                level.playSound(null, pos, SoundEvents.DRIED_GHAST_PLACE_IN_WATER, SoundSource.BLOCKS, 1.0f, 1.0f);
            }
            return true;
        }
        return false;
    }
    
    @Override
    public void setPlacedBy(final Level level, final BlockPos pos, final BlockState state, final LivingEntity placer, final ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        level.playSound(null, pos, ((boolean)state.getValue((Property<Boolean>)DriedGhastBlock.WATERLOGGED)) ? SoundEvents.DRIED_GHAST_PLACE_IN_WATER : SoundEvents.DRIED_GHAST_PLACE, SoundSource.BLOCKS, 1.0f, 1.0f);
    }
    
    public boolean isPathfindable(final BlockState state, final PathComputationType pathComputationType) {
        return false;
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(DriedGhastBlock::new);
        HYDRATION_LEVEL = BlockStateProperties.DRIED_GHAST_HYDRATION_LEVELS;
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        SHAPE = Block.column(10.0, 10.0, 0.0, 10.0);
    }
}
