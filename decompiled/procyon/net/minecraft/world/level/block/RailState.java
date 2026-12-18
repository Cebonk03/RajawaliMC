// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.block;

import net.minecraft.world.level.block.state.StateHolder;
import java.util.Iterator;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.RailShape;
import com.google.common.collect.Lists;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class RailState
{
    private final Level level;
    private final BlockPos pos;
    private final BaseRailBlock block;
    private BlockState state;
    private final boolean isStraight;
    private final List<BlockPos> connections;
    
    public boolean isValid() {
        return this.level.getBlockState(this.pos).getBlock() == this.state.getBlock();
    }
    
    public RailState(final Level level, final BlockPos pos, final BlockState state) {
        this.connections = (List<BlockPos>)Lists.newArrayList();
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.block = (BaseRailBlock)state.getBlock();
        final RailShape railShape = state.getValue(this.block.getShapeProperty());
        this.isStraight = this.block.isStraight();
        this.updateConnections(railShape);
    }
    
    public List<BlockPos> getConnections() {
        return this.connections;
    }
    
    private void updateConnections(final RailShape shape) {
        this.connections.clear();
        switch (shape) {
            case NORTH_SOUTH: {
                this.connections.add(this.pos.north());
                this.connections.add(this.pos.south());
                break;
            }
            case EAST_WEST: {
                this.connections.add(this.pos.west());
                this.connections.add(this.pos.east());
                break;
            }
            case ASCENDING_EAST: {
                this.connections.add(this.pos.west());
                this.connections.add(this.pos.east().above());
                break;
            }
            case ASCENDING_WEST: {
                this.connections.add(this.pos.west().above());
                this.connections.add(this.pos.east());
                break;
            }
            case ASCENDING_NORTH: {
                this.connections.add(this.pos.north().above());
                this.connections.add(this.pos.south());
                break;
            }
            case ASCENDING_SOUTH: {
                this.connections.add(this.pos.north());
                this.connections.add(this.pos.south().above());
                break;
            }
            case SOUTH_EAST: {
                this.connections.add(this.pos.east());
                this.connections.add(this.pos.south());
                break;
            }
            case SOUTH_WEST: {
                this.connections.add(this.pos.west());
                this.connections.add(this.pos.south());
                break;
            }
            case NORTH_WEST: {
                this.connections.add(this.pos.west());
                this.connections.add(this.pos.north());
                break;
            }
            case NORTH_EAST: {
                this.connections.add(this.pos.east());
                this.connections.add(this.pos.north());
                break;
            }
        }
    }
    
    private void removeSoftConnections() {
        for (int i = 0; i < this.connections.size(); ++i) {
            final RailState rail = this.getRail(this.connections.get(i));
            if (rail != null && rail.connectsTo(this)) {
                this.connections.set(i, rail.pos);
            }
            else {
                this.connections.remove(i--);
            }
        }
    }
    
    private boolean hasRail(final BlockPos pos) {
        return BaseRailBlock.isRail(this.level, pos) || BaseRailBlock.isRail(this.level, pos.above()) || BaseRailBlock.isRail(this.level, pos.below());
    }
    
    private RailState getRail(final BlockPos pos) {
        BlockState blockState = this.level.getBlockState(pos);
        if (BaseRailBlock.isRail(blockState)) {
            return new RailState(this.level, pos, blockState);
        }
        BlockPos blockPos = pos.above();
        blockState = this.level.getBlockState(blockPos);
        if (BaseRailBlock.isRail(blockState)) {
            return new RailState(this.level, blockPos, blockState);
        }
        blockPos = pos.below();
        blockState = this.level.getBlockState(blockPos);
        return BaseRailBlock.isRail(blockState) ? new RailState(this.level, blockPos, blockState) : null;
    }
    
    private boolean connectsTo(final RailState state) {
        return this.hasConnection(state.pos);
    }
    
    private boolean hasConnection(final BlockPos pos) {
        for (int i = 0; i < this.connections.size(); ++i) {
            final BlockPos blockPos = this.connections.get(i);
            if (blockPos.getX() == pos.getX() && blockPos.getZ() == pos.getZ()) {
                return true;
            }
        }
        return false;
    }
    
    protected int countPotentialConnections() {
        int i = 0;
        for (final Direction direction : Direction.Plane.HORIZONTAL) {
            if (this.hasRail(this.pos.relative(direction))) {
                ++i;
            }
        }
        return i;
    }
    
    private boolean canConnectTo(final RailState state) {
        return this.connectsTo(state) || this.connections.size() != 2;
    }
    
    private void connectTo(final RailState state) {
        if (!this.isValid() || !state.isValid()) {
            return;
        }
        this.connections.add(state.pos);
        final BlockPos blockPos = this.pos.north();
        final BlockPos blockPos2 = this.pos.south();
        final BlockPos blockPos3 = this.pos.west();
        final BlockPos blockPos4 = this.pos.east();
        final boolean hasConnection = this.hasConnection(blockPos);
        final boolean hasConnection2 = this.hasConnection(blockPos2);
        final boolean hasConnection3 = this.hasConnection(blockPos3);
        final boolean hasConnection4 = this.hasConnection(blockPos4);
        RailShape railShape = null;
        if (hasConnection || hasConnection2) {
            railShape = RailShape.NORTH_SOUTH;
        }
        if (hasConnection3 || hasConnection4) {
            railShape = RailShape.EAST_WEST;
        }
        if (!this.isStraight) {
            if (hasConnection2 && hasConnection4 && !hasConnection && !hasConnection3) {
                railShape = RailShape.SOUTH_EAST;
            }
            if (hasConnection2 && hasConnection3 && !hasConnection && !hasConnection4) {
                railShape = RailShape.SOUTH_WEST;
            }
            if (hasConnection && hasConnection3 && !hasConnection2 && !hasConnection4) {
                railShape = RailShape.NORTH_WEST;
            }
            if (hasConnection && hasConnection4 && !hasConnection2 && !hasConnection3) {
                railShape = RailShape.NORTH_EAST;
            }
        }
        if (railShape == RailShape.NORTH_SOUTH) {
            if (BaseRailBlock.isRail(this.level, blockPos.above())) {
                railShape = RailShape.ASCENDING_NORTH;
            }
            if (BaseRailBlock.isRail(this.level, blockPos2.above())) {
                railShape = RailShape.ASCENDING_SOUTH;
            }
        }
        if (railShape == RailShape.EAST_WEST) {
            if (BaseRailBlock.isRail(this.level, blockPos4.above())) {
                railShape = RailShape.ASCENDING_EAST;
            }
            if (BaseRailBlock.isRail(this.level, blockPos3.above())) {
                railShape = RailShape.ASCENDING_WEST;
            }
        }
        if (railShape == null) {
            railShape = RailShape.NORTH_SOUTH;
        }
        this.state = ((StateHolder<O, BlockState>)this.state).setValue(this.block.getShapeProperty(), railShape);
        this.level.setBlock(this.pos, this.state, 3);
    }
    
    private boolean hasNeighborRail(final BlockPos pos) {
        final RailState rail = this.getRail(pos);
        if (rail == null) {
            return false;
        }
        rail.removeSoftConnections();
        return rail.canConnectTo(this);
    }
    
    public RailState place(final boolean powered, final boolean alwaysPlace, final RailShape shape) {
        final BlockPos blockPos = this.pos.north();
        final BlockPos blockPos2 = this.pos.south();
        final BlockPos blockPos3 = this.pos.west();
        final BlockPos blockPos4 = this.pos.east();
        final boolean hasNeighborRail = this.hasNeighborRail(blockPos);
        final boolean hasNeighborRail2 = this.hasNeighborRail(blockPos2);
        final boolean hasNeighborRail3 = this.hasNeighborRail(blockPos3);
        final boolean hasNeighborRail4 = this.hasNeighborRail(blockPos4);
        RailShape railShape = null;
        final boolean flag = hasNeighborRail || hasNeighborRail2;
        final boolean flag2 = hasNeighborRail3 || hasNeighborRail4;
        if (flag && !flag2) {
            railShape = RailShape.NORTH_SOUTH;
        }
        if (flag2 && !flag) {
            railShape = RailShape.EAST_WEST;
        }
        final boolean flag3 = hasNeighborRail2 && hasNeighborRail4;
        final boolean flag4 = hasNeighborRail2 && hasNeighborRail3;
        final boolean flag5 = hasNeighborRail && hasNeighborRail4;
        final boolean flag6 = hasNeighborRail && hasNeighborRail3;
        if (!this.isStraight) {
            if (flag3 && !hasNeighborRail && !hasNeighborRail3) {
                railShape = RailShape.SOUTH_EAST;
            }
            if (flag4 && !hasNeighborRail && !hasNeighborRail4) {
                railShape = RailShape.SOUTH_WEST;
            }
            if (flag6 && !hasNeighborRail2 && !hasNeighborRail4) {
                railShape = RailShape.NORTH_WEST;
            }
            if (flag5 && !hasNeighborRail2 && !hasNeighborRail3) {
                railShape = RailShape.NORTH_EAST;
            }
        }
        if (railShape == null) {
            if (flag && flag2) {
                railShape = shape;
            }
            else if (flag) {
                railShape = RailShape.NORTH_SOUTH;
            }
            else if (flag2) {
                railShape = RailShape.EAST_WEST;
            }
            if (!this.isStraight) {
                if (powered) {
                    if (flag3) {
                        railShape = RailShape.SOUTH_EAST;
                    }
                    if (flag4) {
                        railShape = RailShape.SOUTH_WEST;
                    }
                    if (flag5) {
                        railShape = RailShape.NORTH_EAST;
                    }
                    if (flag6) {
                        railShape = RailShape.NORTH_WEST;
                    }
                }
                else {
                    if (flag6) {
                        railShape = RailShape.NORTH_WEST;
                    }
                    if (flag5) {
                        railShape = RailShape.NORTH_EAST;
                    }
                    if (flag4) {
                        railShape = RailShape.SOUTH_WEST;
                    }
                    if (flag3) {
                        railShape = RailShape.SOUTH_EAST;
                    }
                }
            }
        }
        if (railShape == RailShape.NORTH_SOUTH) {
            if (BaseRailBlock.isRail(this.level, blockPos.above())) {
                railShape = RailShape.ASCENDING_NORTH;
            }
            if (BaseRailBlock.isRail(this.level, blockPos2.above())) {
                railShape = RailShape.ASCENDING_SOUTH;
            }
        }
        if (railShape == RailShape.EAST_WEST) {
            if (BaseRailBlock.isRail(this.level, blockPos4.above())) {
                railShape = RailShape.ASCENDING_EAST;
            }
            if (BaseRailBlock.isRail(this.level, blockPos3.above())) {
                railShape = RailShape.ASCENDING_WEST;
            }
        }
        if (railShape == null) {
            railShape = shape;
        }
        this.updateConnections(railShape);
        this.state = ((StateHolder<O, BlockState>)this.state).setValue(this.block.getShapeProperty(), railShape);
        if (alwaysPlace || this.level.getBlockState(this.pos) != this.state) {
            this.level.setBlock(this.pos, this.state, 3);
            if (!this.isValid()) {
                return this;
            }
            for (int i = 0; i < this.connections.size(); ++i) {
                final RailState rail = this.getRail(this.connections.get(i));
                if (rail != null && rail.isValid()) {
                    rail.removeSoftConnections();
                    if (rail.canConnectTo(this)) {
                        rail.connectTo(this);
                    }
                }
            }
        }
        return this;
    }
    
    public BlockState getState() {
        return this.level.getBlockState(this.pos);
    }
}
