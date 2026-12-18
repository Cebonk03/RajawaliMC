// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.redstone;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.Iterator;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.RedstoneSide;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.core.Direction;
import net.minecraft.util.debug.DebugSubscription;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.server.level.ServerLevel;
import it.unimi.dsi.fastutil.objects.ObjectIntBiConsumer;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import org.bukkit.event.Event;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import java.util.ArrayDeque;
import net.minecraft.world.level.block.RedStoneWireBlock;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.BlockPos;
import java.util.Deque;

public class ExperimentalRedstoneWireEvaluator extends RedstoneWireEvaluator
{
    private final Deque<BlockPos> wiresToTurnOff;
    private final Deque<BlockPos> wiresToTurnOn;
    private final Object2IntMap<BlockPos> updatedWires;
    
    public ExperimentalRedstoneWireEvaluator(final RedStoneWireBlock wireBlock) {
        super(wireBlock);
        this.wiresToTurnOff = new ArrayDeque<BlockPos>();
        this.wiresToTurnOn = new ArrayDeque<BlockPos>();
        this.updatedWires = new Object2IntLinkedOpenHashMap<BlockPos>();
    }
    
    @Override
    public void updatePowerStrength(final Level level, final BlockPos pos, final BlockState state, final Orientation orientation, final boolean updateShape) {
        final Orientation initialOrientation = getInitialOrientation(level, orientation);
        this.calculateCurrentChanges(level, pos, initialOrientation);
        final ObjectIterator<Object2IntMap.Entry<BlockPos>> objectIterator = this.updatedWires.object2IntEntrySet().iterator();
        boolean flag = true;
        while (objectIterator.hasNext()) {
            final Object2IntMap.Entry<BlockPos> entry = objectIterator.next();
            final BlockPos blockPos = entry.getKey();
            final int intValue = entry.getIntValue();
            int i = unpackPower(intValue);
            final BlockState blockState = level.getBlockState(blockPos);
            final int oldPower = blockState.getValue((Property<Integer>)RedStoneWireBlock.POWER);
            if (oldPower != i) {
                final BlockRedstoneEvent event = new BlockRedstoneEvent(CraftBlock.at(level, blockPos), oldPower, i);
                level.getCraftServer().getPluginManager().callEvent(event);
                i = event.getNewCurrent();
            }
            if (blockState.is(super.wireBlock) && oldPower != i) {
                int i2 = 2;
                if (!updateShape || !flag) {
                    i2 |= 0x80;
                }
                level.setBlock(blockPos, ((StateHolder<O, BlockState>)blockState).setValue((Property<Comparable>)RedStoneWireBlock.POWER, i), i2);
            }
            else {
                objectIterator.remove();
            }
            flag = false;
        }
        this.causeNeighborUpdates(level);
    }
    
    private void causeNeighborUpdates(final Level level) {
        this.updatedWires.forEach((it.unimi.dsi.fastutil.objects.ObjectIntBiConsumer<? super BlockPos>)((blockPos, i) -> {
            final Orientation orientation = unpackOrientation(i);
            final BlockState blockState = level.getBlockState(blockPos);
            for (final Direction direction : orientation.getDirections()) {
                if (isConnected(blockState, direction)) {
                    final BlockPos blockPos2 = blockPos.relative(direction);
                    final BlockState blockState2 = level.getBlockState(blockPos2);
                    final Orientation orientation2 = orientation.withFrontPreserveUp(direction);
                    level.neighborChanged(blockState2, blockPos2, super.wireBlock, orientation2, false);
                    if (!blockState2.isRedstoneConductor(level, blockPos2)) {
                        continue;
                    }
                    for (final Direction direction2 : orientation2.getDirections()) {
                        if (direction2 != direction.getOpposite()) {
                            level.neighborChanged(blockPos2.relative(direction2), super.wireBlock, orientation2.withFrontPreserveUp(direction2));
                        }
                    }
                }
            }
        }));
        if (level instanceof final ServerLevel serverLevel) {
            if (serverLevel.debugSynchronizers().hasAnySubscriberFor(DebugSubscriptions.REDSTONE_WIRE_ORIENTATIONS)) {
                this.updatedWires.forEach((it.unimi.dsi.fastutil.objects.ObjectIntBiConsumer<? super BlockPos>)((blockPos, i) -> serverLevel.debugSynchronizers().sendBlockValue(blockPos, DebugSubscriptions.REDSTONE_WIRE_ORIENTATIONS, unpackOrientation(i))));
            }
        }
    }
    
    private static boolean isConnected(final BlockState state, final Direction direction) {
        final EnumProperty<RedstoneSide> enumProperty = RedStoneWireBlock.PROPERTY_BY_DIRECTION.get(direction);
        return (enumProperty == null) ? (direction == Direction.DOWN) : state.getValue(enumProperty).isConnected();
    }
    
    private static Orientation getInitialOrientation(final Level level, final Orientation orientation) {
        Orientation orientation2;
        if (orientation != null) {
            orientation2 = orientation;
        }
        else {
            orientation2 = Orientation.random(level.random);
        }
        return orientation2.withUp(Direction.UP).withSideBias(Orientation.SideBias.LEFT);
    }
    
    private void calculateCurrentChanges(final Level level, final BlockPos pos, final Orientation orientation) {
        final BlockState blockState = level.getBlockState(pos);
        if (blockState.is(super.wireBlock)) {
            this.setPower(pos, blockState.getValue((Property<Integer>)RedStoneWireBlock.POWER), orientation);
            this.wiresToTurnOff.add(pos);
        }
        else {
            this.propagateChangeToNeighbors(level, pos, 0, orientation, true);
        }
        while (!this.wiresToTurnOff.isEmpty()) {
            final BlockPos blockPos = this.wiresToTurnOff.removeFirst();
            final int _int = this.updatedWires.getInt(blockPos);
            final Orientation orientation2 = unpackOrientation(_int);
            final int i = unpackPower(_int);
            final int blockSignal = this.getBlockSignal(level, blockPos);
            final int incomingWireSignal = this.getIncomingWireSignal(level, blockPos);
            final int max = Math.max(blockSignal, incomingWireSignal);
            int i2;
            if (max < i) {
                if (blockSignal > 0 && !this.wiresToTurnOn.contains(blockPos)) {
                    this.wiresToTurnOn.add(blockPos);
                }
                i2 = 0;
            }
            else {
                i2 = max;
            }
            if (i2 != i) {
                this.setPower(blockPos, i2, orientation2);
            }
            this.propagateChangeToNeighbors(level, blockPos, i2, orientation2, i > max);
        }
        while (!this.wiresToTurnOn.isEmpty()) {
            final BlockPos blockPosx = this.wiresToTurnOn.removeFirst();
            final int _intx = this.updatedWires.getInt(blockPosx);
            final int i3 = unpackPower(_intx);
            final int ix = this.getBlockSignal(level, blockPosx);
            final int blockSignalx = this.getIncomingWireSignal(level, blockPosx);
            final int incomingWireSignalx = Math.max(ix, blockSignalx);
            final Orientation orientation3 = unpackOrientation(_intx);
            if (incomingWireSignalx > i3) {
                this.setPower(blockPosx, incomingWireSignalx, orientation3);
            }
            else if (incomingWireSignalx < i3) {
                throw new IllegalStateException("Turning off wire while trying to turn it on. Should not happen.");
            }
            this.propagateChangeToNeighbors(level, blockPosx, incomingWireSignalx, orientation3, false);
        }
    }
    
    private static int packOrientationAndPower(final Orientation orientation, final int power) {
        return orientation.getIndex() << 4 | power;
    }
    
    private static Orientation unpackOrientation(final int data) {
        return Orientation.fromIndex(data >> 4);
    }
    
    private static int unpackPower(final int data) {
        return data & 0xF;
    }
    
    private void setPower(final BlockPos pos, final int power, final Orientation orientation) {
        this.updatedWires.compute(pos, (blockPos, integer) -> (integer == null) ? packOrientationAndPower(orientation, power) : packOrientationAndPower(unpackOrientation(integer), power));
    }
    
    private void propagateChangeToNeighbors(final Level level, final BlockPos pos, final int power, final Orientation orientation, final boolean canTurnOff) {
        for (final Direction direction : orientation.getHorizontalDirections()) {
            final BlockPos blockPos = pos.relative(direction);
            this.enqueueNeighborWire(level, blockPos, power, orientation.withFront(direction), canTurnOff);
        }
        for (final Direction direction : orientation.getVerticalDirections()) {
            final BlockPos blockPos = pos.relative(direction);
            final boolean isRedstoneConductor = level.getBlockState(blockPos).isRedstoneConductor(level, blockPos);
            for (final Direction direction2 : orientation.getHorizontalDirections()) {
                final BlockPos blockPos2 = pos.relative(direction2);
                if (direction == Direction.UP && !isRedstoneConductor) {
                    final BlockPos blockPos3 = blockPos.relative(direction2);
                    this.enqueueNeighborWire(level, blockPos3, power, orientation.withFront(direction2), canTurnOff);
                }
                else {
                    if (direction != Direction.DOWN || level.getBlockState(blockPos2).isRedstoneConductor(level, blockPos2)) {
                        continue;
                    }
                    final BlockPos blockPos3 = blockPos.relative(direction2);
                    this.enqueueNeighborWire(level, blockPos3, power, orientation.withFront(direction2), canTurnOff);
                }
            }
        }
    }
    
    private void enqueueNeighborWire(final Level level, final BlockPos pos, final int power, final Orientation orientation, final boolean canTurnOff) {
        final BlockState blockState = level.getBlockState(pos);
        if (blockState.is(super.wireBlock)) {
            final int wireSignal = this.getWireSignal(pos, blockState);
            if (wireSignal < power - 1 && !this.wiresToTurnOn.contains(pos)) {
                this.wiresToTurnOn.add(pos);
                this.setPower(pos, wireSignal, orientation);
            }
            if (canTurnOff && wireSignal > power && !this.wiresToTurnOff.contains(pos)) {
                this.wiresToTurnOff.add(pos);
                this.setPower(pos, wireSignal, orientation);
            }
        }
    }
    
    @Override
    protected int getWireSignal(final BlockPos pos, final BlockState state) {
        final int orDefault = this.updatedWires.getOrDefault(pos, -1);
        return (orDefault != -1) ? unpackPower(orDefault) : super.getWireSignal(pos, state);
    }
}
