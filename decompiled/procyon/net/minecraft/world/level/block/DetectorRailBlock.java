// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.AABB;
import java.util.function.Predicate;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import java.util.Iterator;
import net.minecraft.world.level.redstone.Orientation;
import java.util.List;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.level.LevelReader;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.block.Block;
import io.papermc.paper.event.entity.EntityInsideBlockEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import com.mojang.serialization.MapCodec;

public class DetectorRailBlock extends BaseRailBlock
{
    public static final MapCodec<DetectorRailBlock> CODEC;
    public static final EnumProperty<RailShape> SHAPE;
    public static final BooleanProperty POWERED;
    private static final int PRESSED_CHECK_PERIOD = 20;
    
    public MapCodec<DetectorRailBlock> codec() {
        return DetectorRailBlock.CODEC;
    }
    
    public DetectorRailBlock(final Properties properties) {
        super(true, properties);
        this.registerDefaultState(((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)((StateHolder<O, BlockState>)super.stateDefinition.any()).setValue((Property<Comparable>)DetectorRailBlock.POWERED, false)).setValue(DetectorRailBlock.SHAPE, RailShape.NORTH_SOUTH)).setValue((Property<Comparable>)BaseRailBlock.WATERLOGGED, false));
    }
    
    @Override
    protected boolean isSignalSource(final BlockState state) {
        return true;
    }
    
    @Override
    protected void entityInside(final BlockState state, final Level level, final BlockPos pos, final Entity entity, final InsideBlockEffectApplier effectApplier, final boolean pastEdges) {
        if (!new EntityInsideBlockEvent(entity.getBukkitEntity(), CraftBlock.at(level, pos)).callEvent()) {
            return;
        }
        if (!level.isClientSide() && !state.getValue((Property<Boolean>)DetectorRailBlock.POWERED)) {
            this.checkPressed(level, pos, state);
        }
    }
    
    @Override
    protected void tick(final BlockState state, final ServerLevel level, final BlockPos pos, final RandomSource random) {
        if (state.getValue((Property<Boolean>)DetectorRailBlock.POWERED)) {
            this.checkPressed(level, pos, state);
        }
    }
    
    @Override
    protected int getSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        return state.getValue((Property<Boolean>)DetectorRailBlock.POWERED) ? 15 : 0;
    }
    
    @Override
    protected int getDirectSignal(final BlockState state, final BlockGetter level, final BlockPos pos, final Direction side) {
        if (!state.getValue((Property<Boolean>)DetectorRailBlock.POWERED)) {
            return 0;
        }
        return (side == Direction.UP) ? 15 : 0;
    }
    
    private void checkPressed(final Level level, final BlockPos pos, final BlockState state) {
        if (this.canSurvive(state, level, pos)) {
            if (!state.is(this)) {
                return;
            }
            final boolean poweredValue = state.getValue((Property<Boolean>)DetectorRailBlock.POWERED);
            boolean flag = false;
            final List<AbstractMinecart> interactingMinecartOfType = this.getInteractingMinecartOfType(level, pos, AbstractMinecart.class, entity -> true);
            if (!interactingMinecartOfType.isEmpty()) {
                flag = true;
            }
            if (poweredValue != flag) {
                final org.bukkit.block.Block block = CraftBlock.at(level, pos);
                final BlockRedstoneEvent eventRedstone = new BlockRedstoneEvent(block, flag ? 15 : 0, flag ? 15 : 0);
                level.getCraftServer().getPluginManager().callEvent(eventRedstone);
                flag = (eventRedstone.getNewCurrent() > 0);
            }
            if (flag && !poweredValue) {
                final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DetectorRailBlock.POWERED, true);
                level.setBlock(pos, blockState, 3);
                this.updatePowerToConnected(level, pos, blockState, true);
                level.updateNeighborsAt(pos, this);
                level.updateNeighborsAt(pos.below(), this);
                level.setBlocksDirty(pos, state, blockState);
            }
            if (!flag && poweredValue) {
                final BlockState blockState = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)DetectorRailBlock.POWERED, false);
                level.setBlock(pos, blockState, 3);
                this.updatePowerToConnected(level, pos, blockState, false);
                level.updateNeighborsAt(pos, this);
                level.updateNeighborsAt(pos.below(), this);
                level.setBlocksDirty(pos, state, blockState);
            }
            if (flag) {
                level.scheduleTick(pos, this, 20);
            }
            level.updateNeighbourForOutputSignal(pos, this);
        }
    }
    
    protected void updatePowerToConnected(final Level level, final BlockPos pos, final BlockState state, final boolean powered) {
        final RailState railState = new RailState(level, pos, state);
        for (final BlockPos blockPos : railState.getConnections()) {
            final BlockState blockState = level.getBlockState(blockPos);
            level.neighborChanged(blockState, blockPos, blockState.getBlock(), null, false);
        }
    }
    
    @Override
    protected void onPlace(final BlockState state, final Level level, final BlockPos pos, final BlockState oldState, final boolean movedByPiston) {
        if (!oldState.is(state.getBlock())) {
            final BlockState blockState = this.updateState(state, level, pos, movedByPiston);
            this.checkPressed(level, pos, blockState);
        }
    }
    
    @Override
    public Property<RailShape> getShapeProperty() {
        return DetectorRailBlock.SHAPE;
    }
    
    @Override
    protected boolean hasAnalogOutputSignal(final BlockState state) {
        return true;
    }
    
    @Override
    protected int getAnalogOutputSignal(final BlockState state, final Level level, final BlockPos pos, final Direction direction) {
        if (state.getValue((Property<Boolean>)DetectorRailBlock.POWERED)) {
            final List<MinecartCommandBlock> interactingMinecartOfType = this.getInteractingMinecartOfType(level, pos, MinecartCommandBlock.class, cartEntity -> true);
            if (!interactingMinecartOfType.isEmpty()) {
                return interactingMinecartOfType.get(0).getCommandBlock().getSuccessCount();
            }
            final List<AbstractMinecart> interactingMinecartOfType2 = this.getInteractingMinecartOfType(level, pos, AbstractMinecart.class, EntitySelector.CONTAINER_ENTITY_SELECTOR);
            if (!interactingMinecartOfType2.isEmpty()) {
                return AbstractContainerMenu.getRedstoneSignalFromContainer((Container)interactingMinecartOfType2.get(0));
            }
        }
        return 0;
    }
    
    private <T extends AbstractMinecart> List<T> getInteractingMinecartOfType(final Level level, final BlockPos pos, final Class<T> cartType, final Predicate<Entity> filter) {
        return level.getEntitiesOfClass(cartType, this.getSearchBB(pos), (Predicate<? super T>)filter);
    }
    
    private AABB getSearchBB(final BlockPos pos) {
        final double d = 0.2;
        return new AABB(pos.getX() + 0.2, pos.getY(), pos.getZ() + 0.2, pos.getX() + 1 - 0.2, pos.getY() + 1 - 0.2, pos.getZ() + 1 - 0.2);
    }
    
    @Override
    protected BlockState rotate(final BlockState state, final Rotation rotation) {
        final RailShape railShape = state.getValue(DetectorRailBlock.SHAPE);
        final RailShape railShape2 = this.rotate(railShape, rotation);
        return ((StateHolder<O, BlockState>)state).setValue(DetectorRailBlock.SHAPE, railShape2);
    }
    
    @Override
    protected BlockState mirror(final BlockState state, final Mirror mirror) {
        final RailShape railShape = state.getValue(DetectorRailBlock.SHAPE);
        final RailShape railShape2 = this.mirror(railShape, mirror);
        return ((StateHolder<O, BlockState>)state).setValue(DetectorRailBlock.SHAPE, railShape2);
    }
    
    @Override
    protected void createBlockStateDefinition(final StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DetectorRailBlock.SHAPE, DetectorRailBlock.POWERED, BaseRailBlock.WATERLOGGED);
    }
    
    static {
        CODEC = BlockBehaviour.simpleCodec(DetectorRailBlock::new);
        SHAPE = BlockStateProperties.RAIL_SHAPE_STRAIGHT;
        POWERED = BlockStateProperties.POWERED;
    }
}
