// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import java.util.function.Function;
import java.util.Map;
import java.util.HashMap;
import java.util.function.IntFunction;
import java.util.function.Consumer;
import java.util.Objects;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.SideChainPart;
import net.minecraft.world.level.block.state.BlockState;

public interface SideChainPartBlock
{
    SideChainPart getSideChainPart(final BlockState p0);
    
    BlockState setSideChainPart(final BlockState p0, final SideChainPart p1);
    
    Direction getFacing(final BlockState p0);
    
    boolean isConnectable(final BlockState p0);
    
    int getMaxChainLength();
    
    default List<BlockPos> getAllBlocksConnectedTo(final LevelAccessor level, final BlockPos pos) {
        final BlockState blockState = level.getBlockState(pos);
        if (!this.isConnectable(blockState)) {
            return List.of();
        }
        final Neighbors neighbors = this.getNeighbors(level, pos, this.getFacing(blockState));
        final List<BlockPos> list = new LinkedList<BlockPos>();
        list.add(pos);
        final Neighbors obj = neighbors;
        Objects.requireNonNull(obj);
        final IntFunction<Neighbor> neighborGetter = obj::left;
        final SideChainPart left = SideChainPart.LEFT;
        final List<BlockPos> obj2 = list;
        Objects.requireNonNull((LinkedList)obj2);
        this.addBlocksConnectingTowards(neighborGetter, left, (Consumer<BlockPos>)obj2::addFirst);
        final Neighbors obj3 = neighbors;
        Objects.requireNonNull(obj3);
        final IntFunction<Neighbor> neighborGetter2 = obj3::right;
        final SideChainPart right = SideChainPart.RIGHT;
        final List<BlockPos> obj4 = list;
        Objects.requireNonNull((LinkedList)obj4);
        this.addBlocksConnectingTowards(neighborGetter2, right, (Consumer<BlockPos>)obj4::addLast);
        return list;
    }
    
    default void addBlocksConnectingTowards(final IntFunction<Neighbor> neighborGetter, final SideChainPart chainPart, final Consumer<BlockPos> output) {
        for (int i = 1; i < this.getMaxChainLength(); ++i) {
            final Neighbor neighbor = neighborGetter.apply(i);
            if (neighbor.connectsTowards(chainPart)) {
                output.accept(neighbor.pos());
            }
            if (neighbor.isUnconnectableOrChainEnd()) {
                break;
            }
        }
    }
    
    default void updateNeighborsAfterPoweringDown(final LevelAccessor level, final BlockPos pos, final BlockState state) {
        final Neighbors neighbors = this.getNeighbors(level, pos, this.getFacing(state));
        neighbors.left().disconnectFromRight();
        neighbors.right().disconnectFromLeft();
    }
    
    default void updateSelfAndNeighborsOnPoweringUp(final LevelAccessor level, final BlockPos pos, final BlockState state, final BlockState oldState) {
        if (this.isConnectable(state) && !this.isBeingUpdatedByNeighbor(state, oldState)) {
            final Neighbors neighbors = this.getNeighbors(level, pos, this.getFacing(state));
            SideChainPart sideChainPart = SideChainPart.UNCONNECTED;
            final int i = neighbors.left().isConnectable() ? this.getAllBlocksConnectedTo(level, neighbors.left().pos()).size() : 0;
            final int i2 = neighbors.right().isConnectable() ? this.getAllBlocksConnectedTo(level, neighbors.right().pos()).size() : 0;
            int i3 = 1;
            if (this.canConnect(i, i3)) {
                sideChainPart = sideChainPart.whenConnectedToTheLeft();
                neighbors.left().connectToTheRight();
                i3 += i;
            }
            if (this.canConnect(i2, i3)) {
                sideChainPart = sideChainPart.whenConnectedToTheRight();
                neighbors.right().connectToTheLeft();
            }
            this.setPart(level, pos, sideChainPart);
        }
    }
    
    default boolean canConnect(final int segmentLength, final int currentChainLength) {
        return segmentLength > 0 && currentChainLength + segmentLength <= this.getMaxChainLength();
    }
    
    default boolean isBeingUpdatedByNeighbor(final BlockState state, final BlockState oldState) {
        final boolean isConnected = this.getSideChainPart(state).isConnected();
        final boolean flag = this.isConnectable(oldState) && this.getSideChainPart(oldState).isConnected();
        return isConnected || flag;
    }
    
    default Neighbors getNeighbors(final LevelAccessor level, final BlockPos center, final Direction facing) {
        return new Neighbors(this, level, facing, center, new HashMap<BlockPos, Neighbor>());
    }
    
    default void setPart(final LevelAccessor level, final BlockPos pos, final SideChainPart chainPart) {
        final BlockState blockState = level.getBlockState(pos);
        if (this.getSideChainPart(blockState) != chainPart) {
            level.setBlock(pos, this.setSideChainPart(blockState, chainPart), 3);
        }
    }
    
    record EmptyNeighbor(BlockPos pos) implements Neighbor {
        @Override
        public boolean isConnectable() {
            return false;
        }
        
        @Override
        public boolean isUnconnectableOrChainEnd() {
            return true;
        }
        
        @Override
        public boolean connectsTowards(final SideChainPart chainPart) {
            return false;
        }
    }
    
    public sealed interface Neighbor permits EmptyNeighbor, SideChainNeighbor
    {
        BlockPos pos();
        
        boolean isConnectable();
        
        boolean isUnconnectableOrChainEnd();
        
        boolean connectsTowards(final SideChainPart p0);
        
        default void connectToTheRight() {
        }
        
        default void connectToTheLeft() {
        }
        
        default void disconnectFromRight() {
        }
        
        default void disconnectFromLeft() {
        }
    }
    
    record Neighbors(SideChainPartBlock block, LevelAccessor level, Direction facing, BlockPos center, Map<BlockPos, Neighbor> cache) {
        private boolean isConnectableToThisBlock(final BlockState state) {
            return this.block.isConnectable(state) && this.block.getFacing(state) == this.facing;
        }
        
        private Neighbor createNewNeighbor(final BlockPos pos) {
            final BlockState blockState = this.level.getBlockState(pos);
            final SideChainPart sideChainPart = this.isConnectableToThisBlock(blockState) ? this.block.getSideChainPart(blockState) : null;
            return (sideChainPart == null) ? new EmptyNeighbor(pos) : new SideChainNeighbor(this.level, this.block, pos, sideChainPart);
        }
        
        private Neighbor getOrCreateNeighbor(final Direction direction, final Integer distance) {
            return this.cache.computeIfAbsent(this.center.relative(direction, distance), this::createNewNeighbor);
        }
        
        public Neighbor left(final int distance) {
            return this.getOrCreateNeighbor(this.facing.getClockWise(), distance);
        }
        
        public Neighbor right(final int distance) {
            return this.getOrCreateNeighbor(this.facing.getCounterClockWise(), distance);
        }
        
        public Neighbor left() {
            return this.left(1);
        }
        
        public Neighbor right() {
            return this.right(1);
        }
    }
    
    record SideChainNeighbor(LevelAccessor level, SideChainPartBlock block, BlockPos pos, SideChainPart part) implements Neighbor {
        @Override
        public boolean isConnectable() {
            return true;
        }
        
        @Override
        public boolean isUnconnectableOrChainEnd() {
            return this.part.isChainEnd();
        }
        
        @Override
        public boolean connectsTowards(final SideChainPart chainPart) {
            return this.part.isConnectionTowards(chainPart);
        }
        
        @Override
        public void connectToTheRight() {
            this.block.setPart(this.level, this.pos, this.part.whenConnectedToTheRight());
        }
        
        @Override
        public void connectToTheLeft() {
            this.block.setPart(this.level, this.pos, this.part.whenConnectedToTheLeft());
        }
        
        @Override
        public void disconnectFromRight() {
            this.block.setPart(this.level, this.pos, this.part.whenDisconnectedFromTheRight());
        }
        
        @Override
        public void disconnectFromLeft() {
            this.block.setPart(this.level, this.pos, this.part.whenDisconnectedFromTheLeft());
        }
    }
}
