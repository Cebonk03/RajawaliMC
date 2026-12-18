// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import com.google.common.collect.Maps;
import net.minecraft.util.Util;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.Holder;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.redstone.Orientation;
import org.bukkit.event.Cancellable;
import net.minecraft.sounds.SoundEvent;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityInteractEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.universeprojects.api.fenix.InteractSource;
import org.bukkit.event.block.Action;
import net.minecraft.world.entity.player.Player;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import org.bukkit.craftbukkit.block.CraftBlock;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.Entity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.util.Mth;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import java.util.function.Function;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.world.level.block.state.properties.Tilt;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class BigDripleafBlock extends HorizontalDirectionalBlock implements BonemealableBlock, SimpleWaterloggedBlock
{
    public static final MapCodec<BigDripleafBlock> CODEC;
    private static final BooleanProperty WATERLOGGED;
    private static final EnumProperty<Tilt> TILT;
    private static final int NO_TICK = -1;
    private static final Object2IntMap<Tilt> DELAY_UNTIL_NEXT_TILT_STATE;
    private static final int MAX_GEN_HEIGHT = 5;
    private static final int ENTITY_DETECTION_MIN_Y = 11;
    private static final int LOWEST_LEAF_TOP = 13;
    private static final Map<Tilt, VoxelShape> SHAPE_LEAF;
    private final Function<BlockState, VoxelShape> shapes;
    
    public MapCodec<BigDripleafBlock> codec() {
        return BigDripleafBlock.CODEC;
    }
    
    protected BigDripleafBlock(final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)BigDripleafBlock.WATERLOGGED, false)).setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)).setValue(BigDripleafBlock.TILT, Tilt.NONE));
        this.shapes = this.makeShapes();
    }
    
    private Function<BlockState, VoxelShape> makeShapes() {
        final Map<Direction, VoxelShape> map = Shapes.rotateHorizontal(Block.column(6.0, 0.0, 13.0).move(0.0, 0.0, 0.25).optimize());
        return this.getShapeForEachState(blockState -> Shapes.or(BigDripleafBlock.SHAPE_LEAF.get(blockState.getValue(BigDripleafBlock.TILT)), map.get(blockState.getValue(HorizontalDirectionalBlock.FACING))), (Property<?>[])new Property[] { BigDripleafBlock.WATERLOGGED });
    }
    
    public static void placeWithRandomHeight(final LevelAccessor level, final RandomSource random, final BlockPos pos, final Direction direction) {
        final int randomInt = Mth.nextInt(random, 2, 5);
        final BlockPos.MutableBlockPos mutableBlockPos = pos.mutable();
        int i = 0;
        while (i < randomInt && canPlaceAt(level, mutableBlockPos, level.getBlockState(mutableBlockPos))) {
            ++i;
            mutableBlockPos.move(Direction.UP);
        }
        final int i2 = pos.getY() + i - 1;
        mutableBlockPos.setY(pos.getY());
        while (mutableBlockPos.getY() < i2) {
            BigDripleafStemBlock.place(level, mutableBlockPos, level.getFluidState(mutableBlockPos), direction);
            mutableBlockPos.move(Direction.UP);
        }
        place(level, mutableBlockPos, level.getFluidState(mutableBlockPos), direction);
    }
    
    private static boolean canReplace(final BlockState state) {
        return state.isAir() || state.is(Blocks.WATER) || state.is(Blocks.SMALL_DRIPLEAF);
    }
    
    protected static boolean canPlaceAt(final LevelHeightAccessor level, final BlockPos pos, final BlockState state) {
        return !level.isOutsideBuildHeight(pos) && canReplace(state);
    }
    
    protected static boolean place(final LevelAccessor level, final BlockPos pos, final FluidState fluidState, final Direction direction) {
        final BlockState blockState = ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)Blocks.BIG_DRIPLEAF.defaultBlockState()).setValue((Property<Comparable>)BigDripleafBlock.WATERLOGGED, fluidState.isSourceOfType(Fluids.WATER))).setValue(HorizontalDirectionalBlock.FACING, direction);
        return level.setBlock(pos, blockState, 3);
    }
    
    @Override
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult hit, final Projectile projectile) {
        this.setTiltAndScheduleTick(state, level, hit.getBlockPos(), Tilt.FULL, SoundEvents.BIG_DRIPLEAF_TILT_DOWN, projectile);
    }
    
    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue((Property<Boolean>)BigDripleafBlock.WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
    
    @Override
    protected boolean canSurvive(final BlockState state, final LevelReader level, final BlockPos pos) {
        final BlockPos blockPos = pos.below();
        final BlockState blockState = level.getBlockState(blockPos);
        return blockState.is(this) || blockState.is(Blocks.BIG_DRIPLEAF_STEM) || blockState.is(BlockTags.BIG_DRIPLEAF_PLACEABLE);
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (state.getValue((Property<Boolean>)BigDripleafBlock.WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return (direction == Direction.UP && neighborState.is(this)) ? Blocks.BIG_DRIPLEAF_STEM.withPropertiesOf(state) : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    public boolean isValidBonemealTarget(final LevelReader level, final BlockPos pos, final BlockState state) {
        final BlockState blockState = level.getBlockState(pos.above());
        return canReplace(blockState);
    }
    
    @Override
    public boolean isBonemealSuccess(final Level level, final RandomSource random, final BlockPos pos, final BlockState state) {
        return true;
    }
    
    @Override
    public void performBonemeal(final ServerLevel level, final RandomSource random, final BlockPos pos, final BlockState state) {
        final BlockPos blockPos = pos.above();
        final BlockState blockState = level.getBlockState(blockPos);
        if (canPlaceAt(level, blockPos, blockState)) {
            final Direction direction = state.getValue(HorizontalDirectionalBlock.FACING);
            BigDripleafStemBlock.place(level, pos, state.getFluidState(), direction);
            place(level, blockPos, blockState.getFluidState(), direction);
        }
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (UniverseConfig.disableDripLeafInsideCheck) {
            return;
        }
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (!level.isClientSide() && state.getValue(BigDripleafBlock.TILT) == Tilt.NONE && canEntityTilt(pos, entity) && !level.hasNeighborSignal(pos)) {
            Cancellable cancellable;
            if (entity instanceof final Player player) {
                cancellable = CraftEventFactory.callPlayerInteractEvent(player, Action.PHYSICAL, pos, null, null, null, InteractSource.STEP_ON_DRIP_LEAF);
            }
            else {
                cancellable = new EntityInteractEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos));
                level.getCraftServer().getPluginManager().callEvent((Event)cancellable);
            }
            if (cancellable.isCancelled()) {
                return;
            }
            this.setTiltAndScheduleTick(state, level, pos, Tilt.UNSTABLE, null, entity);
        }
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (level.hasNeighborSignal(pos)) {
            resetTilt(state, level, pos);
        }
        else {
            final Tilt tilt = state.getValue(BigDripleafBlock.TILT);
            if (tilt == Tilt.UNSTABLE) {
                this.setTiltAndScheduleTick(state, level, pos, Tilt.PARTIAL, SoundEvents.BIG_DRIPLEAF_TILT_DOWN, null);
            }
            else if (tilt == Tilt.PARTIAL) {
                this.setTiltAndScheduleTick(state, level, pos, Tilt.FULL, SoundEvents.BIG_DRIPLEAF_TILT_DOWN, null);
            }
            else if (tilt == Tilt.FULL) {
                resetTilt(state, level, pos);
            }
        }
    }
    
    @Override
    protected void neighborChanged(final BlockState state, final Level level, final BlockPos pos, final Block neighborBlock, final Orientation orientation, final boolean movedByPiston) {
        if (level.hasNeighborSignal(pos)) {
            resetTilt(state, level, pos);
        }
    }
    
    private static void playTiltSound(final Level level, final BlockPos pos, final SoundEvent sound) {
        final float f = Mth.randomBetween(level.random, 0.8f, 1.2f);
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0f, f);
    }
    
    private static boolean canEntityTilt(final BlockPos pos, final Entity entity) {
        return entity.onGround() && entity.position().y > pos.getY() + 0.6875f;
    }
    
    private void setTiltAndScheduleTick(final BlockState state, final Level level, final BlockPos pos, final Tilt tilt, final SoundEvent sound, final Entity entity) {
        if (!setTilt(state, level, pos, tilt, entity)) {
            return;
        }
        if (sound != null) {
            playTiltSound(level, pos, sound);
        }
        final int _int = BigDripleafBlock.DELAY_UNTIL_NEXT_TILT_STATE.getInt(tilt);
        if (_int != -1) {
            level.scheduleTick(pos, this, _int);
        }
    }
    
    private static void resetTilt(final BlockState state, final Level level, final BlockPos pos) {
        setTilt(state, level, pos, Tilt.NONE, null);
        if (state.getValue(BigDripleafBlock.TILT) != Tilt.NONE) {
            playTiltSound(level, pos, SoundEvents.BIG_DRIPLEAF_TILT_UP);
        }
    }
    
    private static boolean setTilt(final BlockState state, final Level level, final BlockPos pos, final Tilt tilt, final Entity entity) {
        if (entity != null && !CraftEventFactory.callEntityChangeBlockEvent(entity, pos, ((StateHolder<O, BlockState>)state).setValue(BigDripleafBlock.TILT, tilt))) {
            return false;
        }
        final Tilt tilt2 = state.getValue(BigDripleafBlock.TILT);
        level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue(BigDripleafBlock.TILT, tilt), 2);
        if (tilt.causesVibration() && tilt != tilt2) {
            level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
        }
        return true;
    }
    
    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return BigDripleafBlock.SHAPE_LEAF.get(state.getValue(BigDripleafBlock.TILT));
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return this.shapes.apply(state);
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        final BlockState blockState = context.getLevel().getBlockState(context.getClickedPos().below());
        final FluidState fluidState = context.getLevel().getFluidState(context.getClickedPos());
        final boolean flag = blockState.is(Blocks.BIG_DRIPLEAF) || blockState.is(Blocks.BIG_DRIPLEAF_STEM);
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)BigDripleafBlock.WATERLOGGED, fluidState.isSourceOfType(Fluids.WATER))).setValue(HorizontalDirectionalBlock.FACING, flag ? blockState.getValue(HorizontalDirectionalBlock.FACING) : context.getHorizontalDirection().getOpposite());
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BigDripleafBlock.WATERLOGGED, HorizontalDirectionalBlock.FACING, BigDripleafBlock.TILT);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(BigDripleafBlock::new);
        WATERLOGGED = BlockStateProperties.WATERLOGGED;
        TILT = BlockStateProperties.TILT;
        DELAY_UNTIL_NEXT_TILT_STATE = Util.make(new Object2IntArrayMap(), map -> {
            map.defaultReturnValue(-1);
            map.put(Tilt.UNSTABLE, 10);
            map.put(Tilt.PARTIAL, 10);
            map.put(Tilt.FULL, 100);
            return;
        });
        SHAPE_LEAF = Maps.newEnumMap((Map<Enum, ?>)Map.of(Tilt.NONE, Block.column(16.0, 11.0, 15.0), Tilt.UNSTABLE, Block.column(16.0, 11.0, 15.0), Tilt.PARTIAL, Block.column(16.0, 11.0, 13.0), (K)Tilt.FULL, Shapes.empty()));
    }
}
