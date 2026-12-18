// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import java.util.function.BiFunction;
import com.mojang.datafixers.kinds.Applicative;
import net.minecraft.core.registries.BuiltInRegistries;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.state.StateDefinition;
import org.bukkit.event.Cancellable;
import org.bukkit.plugin.PluginManager;
import java.util.Iterator;
import net.minecraft.core.Vec3i;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityInteractEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import com.universeprojects.api.fenix.InteractSource;
import org.bukkit.event.block.Action;
import java.util.List;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.LevelReader;
import io.papermc.paper.configuration.GlobalConfiguration;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.core.Direction;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import com.mojang.serialization.MapCodec;

public class TripWireBlock extends Block
{
    public static final MapCodec<TripWireBlock> CODEC;
    public static final BooleanProperty POWERED;
    public static final BooleanProperty ATTACHED;
    public static final BooleanProperty DISARMED;
    public static final BooleanProperty NORTH;
    public static final BooleanProperty EAST;
    public static final BooleanProperty SOUTH;
    public static final BooleanProperty WEST;
    private static final Map<Direction, BooleanProperty> PROPERTY_BY_DIRECTION;
    private static final VoxelShape SHAPE_ATTACHED;
    private static final VoxelShape SHAPE_NOT_ATTACHED;
    private static final int RECHECK_PERIOD = 10;
    private final Block hook;
    
    public MapCodec<TripWireBlock> codec() {
        return TripWireBlock.CODEC;
    }
    
    public TripWireBlock(final Block hook, final Properties properties) {
        super(properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)TripWireBlock.POWERED, false)).setValue((Property<Comparable>)TripWireBlock.ATTACHED, false)).setValue((Property<Comparable>)TripWireBlock.DISARMED, false)).setValue((Property<Comparable>)TripWireBlock.NORTH, false)).setValue((Property<Comparable>)TripWireBlock.EAST, false)).setValue((Property<Comparable>)TripWireBlock.SOUTH, false)).setValue((Property<Comparable>)TripWireBlock.WEST, false));
        this.hook = hook;
    }
    
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return state.getValue((Property<Boolean>)TripWireBlock.ATTACHED) ? TripWireBlock.SHAPE_ATTACHED : TripWireBlock.SHAPE_NOT_ATTACHED;
    }
    
    @Override
    public BlockState getStateForPlacement(final BlockPlaceContext context) {
        if (GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) {
            return this.defaultBlockState();
        }
        final BlockGetter level = context.getLevel();
        final BlockPos clickedPos = context.getClickedPos();
        return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)this.defaultBlockState()).setValue((Property<Comparable>)TripWireBlock.NORTH, this.shouldConnectTo(level.getBlockState(clickedPos.north()), Direction.NORTH))).setValue((Property<Comparable>)TripWireBlock.EAST, this.shouldConnectTo(level.getBlockState(clickedPos.east()), Direction.EAST))).setValue((Property<Comparable>)TripWireBlock.SOUTH, this.shouldConnectTo(level.getBlockState(clickedPos.south()), Direction.SOUTH))).setValue((Property<Comparable>)TripWireBlock.WEST, this.shouldConnectTo(level.getBlockState(clickedPos.west()), Direction.WEST));
    }
    
    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess scheduledTickAccess, final BlockPos pos, final Direction direction, final BlockPos neighborPos, final BlockState neighborState, final RandomSource random) {
        if (GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) {
            return state;
        }
        return direction.getAxis().isHorizontal() ? ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TripWireBlock.PROPERTY_BY_DIRECTION.get(direction), this.shouldConnectTo(neighborState, direction)) : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) {
            return;
        }
        if (!oldState.is(state.getBlock())) {
            this.updateSource(level, pos, state);
        }
    }
    
    @Override
    protected void affectNeighborsAfterRemoval(final BlockState state, final ServerLevel level, final BlockPos pos, final boolean movedByPiston) {
        if (GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) {
            return;
        }
        if (!movedByPiston) {
            this.updateSource(level, pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TripWireBlock.POWERED, true));
        }
    }
    
    @Override
    public BlockState playerWillDestroy(final Level level, final BlockPos pos, final BlockState state, final Player player) {
        if (GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) {
            return state;
        }
        if (!level.isClientSide() && !player.getMainHandItem().isEmpty() && player.getMainHandItem().is(Items.SHEARS)) {
            level.setBlock(pos, ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TripWireBlock.DISARMED, true), 260);
            level.gameEvent(player, GameEvent.SHEAR, pos);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
    
    private void updateSource(final Level level, final BlockPos pos, final BlockState state) {
        if (GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) {
            return;
        }
        for (final Direction direction : new Direction[] { Direction.SOUTH, Direction.WEST }) {
            int i = 1;
            while (i < 42) {
                final BlockPos blockPos = pos.relative(direction, i);
                final BlockState blockState = level.getBlockState(blockPos);
                if (blockState.is(this.hook)) {
                    if (blockState.getValue(TripWireHookBlock.FACING) == direction.getOpposite()) {
                        TripWireHookBlock.calculateState(level, blockPos, blockState, false, true, i, state);
                        break;
                    }
                    break;
                }
                else {
                    if (!blockState.is(this)) {
                        break;
                    }
                    ++i;
                }
            }
        }
    }
    
    @Override
    protected VoxelShape getEntityInsideCollisionShape(final BlockState state, final BlockGetter level, final BlockPos pos, final Entity entity) {
        return state.getShape(level, pos);
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) {
            return;
        }
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (!level.isClientSide() && !state.getValue((Property<Boolean>)TripWireBlock.POWERED)) {
            this.checkPressed(level, pos, List.of(entity));
        }
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (GlobalConfiguration.get().blockUpdates.disableTripwireUpdates) {
            return;
        }
        if (level.getBlockState(pos).getValue((Property<Boolean>)TripWireBlock.POWERED)) {
            this.checkPressed(level, pos);
        }
    }
    
    private void checkPressed(final Level level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        final List<? extends Entity> entities = level.getEntities(null, blockState.getShape(level, pos).bounds().move(pos));
        this.checkPressed(level, pos, entities);
    }
    
    private void checkPressed(final Level level, final BlockPos pos, final List<? extends Entity> entities) {
        BlockState blockState = level.getBlockState(pos);
        final boolean poweredValue = blockState.getValue((Property<Boolean>)TripWireBlock.POWERED);
        boolean flag = false;
        if (!entities.isEmpty()) {
            for (final Entity entity : entities) {
                if (!entity.isIgnoringBlockTriggers()) {
                    flag = true;
                    break;
                }
            }
        }
        if (poweredValue != flag && flag && blockState.getValue((Property<Boolean>)TripWireBlock.ATTACHED)) {
            final PluginManager manager = level.getCraftServer().getPluginManager();
            final org.bukkit.block.Block block = CraftBlock.at(level, pos);
            boolean allowed = false;
            for (final Object object : entities) {
                if (object != null) {
                    Cancellable cancellable;
                    if (object instanceof final Player player) {
                        cancellable = CraftEventFactory.callPlayerInteractEvent(player, Action.PHYSICAL, pos, null, null, null, InteractSource.TRIPWIRE);
                    }
                    else {
                        if (!(object instanceof Entity)) {
                            continue;
                        }
                        cancellable = new EntityInteractEvent(((Entity)object).getBukkitEntity(), block);
                        manager.callEvent((Event)cancellable);
                    }
                    if (!cancellable.isCancelled()) {
                        allowed = true;
                        break;
                    }
                    continue;
                }
            }
            if (!allowed) {
                return;
            }
        }
        if (flag != poweredValue) {
            blockState = ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)TripWireBlock.POWERED, flag);
            level.setBlock(pos, blockState, 3);
            this.updateSource(level, pos, blockState);
        }
        if (flag) {
            level.scheduleTick(new BlockPos(pos), this, 10);
        }
    }
    
    public boolean shouldConnectTo(final BlockState state, final Direction direction) {
        return state.is(this.hook) ? (state.getValue(TripWireHookBlock.FACING) == direction.getOpposite()) : state.is(this);
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        switch (rotation) {
            case CLOCKWISE_180: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TripWireBlock.NORTH, (Boolean)state.getValue((Property<V>)TripWireBlock.SOUTH))).setValue((Property<Comparable>)TripWireBlock.EAST, (Boolean)state.getValue((Property<V>)TripWireBlock.WEST))).setValue((Property<Comparable>)TripWireBlock.SOUTH, (Boolean)state.getValue((Property<V>)TripWireBlock.NORTH))).setValue((Property<Comparable>)TripWireBlock.WEST, (Boolean)state.getValue((Property<V>)TripWireBlock.EAST));
            }
            case COUNTERCLOCKWISE_90: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TripWireBlock.NORTH, (Boolean)state.getValue((Property<V>)TripWireBlock.EAST))).setValue((Property<Comparable>)TripWireBlock.EAST, (Boolean)state.getValue((Property<V>)TripWireBlock.SOUTH))).setValue((Property<Comparable>)TripWireBlock.SOUTH, (Boolean)state.getValue((Property<V>)TripWireBlock.WEST))).setValue((Property<Comparable>)TripWireBlock.WEST, (Boolean)state.getValue((Property<V>)TripWireBlock.NORTH));
            }
            case CLOCKWISE_90: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TripWireBlock.NORTH, (Boolean)state.getValue((Property<V>)TripWireBlock.WEST))).setValue((Property<Comparable>)TripWireBlock.EAST, (Boolean)state.getValue((Property<V>)TripWireBlock.NORTH))).setValue((Property<Comparable>)TripWireBlock.SOUTH, (Boolean)state.getValue((Property<V>)TripWireBlock.EAST))).setValue((Property<Comparable>)TripWireBlock.WEST, (Boolean)state.getValue((Property<V>)TripWireBlock.SOUTH));
            }
            default: {
                return state;
            }
        }
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        switch (mirror) {
            case LEFT_RIGHT: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TripWireBlock.NORTH, (Boolean)state.getValue((Property<V>)TripWireBlock.SOUTH))).setValue((Property<Comparable>)TripWireBlock.SOUTH, (Boolean)state.getValue((Property<V>)TripWireBlock.NORTH));
            }
            case FRONT_BACK: {
                return ((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)TripWireBlock.EAST, (Boolean)state.getValue((Property<V>)TripWireBlock.WEST))).setValue((Property<Comparable>)TripWireBlock.WEST, (Boolean)state.getValue((Property<V>)TripWireBlock.EAST));
            }
            default: {
                return super.mirror(state, mirror);
            }
        }
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TripWireBlock.POWERED, TripWireBlock.ATTACHED, TripWireBlock.DISARMED, TripWireBlock.NORTH, TripWireBlock.EAST, TripWireBlock.WEST, TripWireBlock.SOUTH);
    }
    
    static {
        CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("hook").forGetter(tripwire -> tripwire.hook), BlockBehaviour.propertiesCodec()).apply(instance, TripWireBlock::new));
        POWERED = BlockStateProperties.POWERED;
        ATTACHED = BlockStateProperties.ATTACHED;
        DISARMED = BlockStateProperties.DISARMED;
        NORTH = PipeBlock.NORTH;
        EAST = PipeBlock.EAST;
        SOUTH = PipeBlock.SOUTH;
        WEST = PipeBlock.WEST;
        PROPERTY_BY_DIRECTION = CrossCollisionBlock.PROPERTY_BY_DIRECTION;
        SHAPE_ATTACHED = Block.column(16.0, 1.0, 2.5);
        SHAPE_NOT_ATTACHED = Block.column(16.0, 0.0, 8.0);
    }
}
