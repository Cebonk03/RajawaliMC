// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.redstone;

import net.minecraft.world.level.block.state.StateHolder;
import net.minecraft.world.level.ScheduledTickAccess;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockRedstoneEvent;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.properties.Property;
import java.util.Iterator;
import net.minecraft.world.level.redstone.Orientation;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import com.google.common.collect.Maps;
import com.google.common.collect.Lists;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import java.util.Map;
import java.util.List;
import net.minecraft.world.level.block.RedStoneWireBlock;

public final class RedstoneWireTurbo
{
    private final RedStoneWireBlock wire;
    private List<UpdateNode> updateQueue0;
    private List<UpdateNode> updateQueue1;
    private List<UpdateNode> updateQueue2;
    private static final boolean[] update_redstone;
    private static final int North = 0;
    private static final int East = 1;
    private static final int South = 2;
    private static final int West = 3;
    private static final int[] forward_is_north;
    private static final int[] forward_is_east;
    private static final int[] forward_is_south;
    private static final int[] forward_is_west;
    private static final int[][] reordering;
    private final Map<BlockPos, UpdateNode> nodeCache;
    private static final boolean old_current_change = false;
    private int currentWalkLayer;
    private static final int[] rs_neighbors;
    private static final int[] rs_neighbors_up;
    private static final int[] rs_neighbors_dn;
    private static final Direction[] UPDATE_SHAPE_ORDER;
    
    public RedstoneWireTurbo(final RedStoneWireBlock wire) {
        this.updateQueue0 = (List<UpdateNode>)Lists.newArrayList();
        this.updateQueue1 = (List<UpdateNode>)Lists.newArrayList();
        this.updateQueue2 = (List<UpdateNode>)Lists.newArrayList();
        this.nodeCache = (Map<BlockPos, UpdateNode>)Maps.newHashMap();
        this.currentWalkLayer = 0;
        this.wire = wire;
    }
    
    public static BlockPos[] computeAllNeighbors(final BlockPos pos) {
        final int x = pos.getX();
        final int y = pos.getY();
        final int z = pos.getZ();
        final BlockPos[] n = { new BlockPos(x - 1, y, z), new BlockPos(x + 1, y, z), new BlockPos(x, y - 1, z), new BlockPos(x, y + 1, z), new BlockPos(x, y, z - 1), new BlockPos(x, y, z + 1), new BlockPos(x - 2, y, z), new BlockPos(x - 1, y - 1, z), new BlockPos(x - 1, y + 1, z), new BlockPos(x - 1, y, z - 1), new BlockPos(x - 1, y, z + 1), new BlockPos(x + 2, y, z), new BlockPos(x + 1, y - 1, z), new BlockPos(x + 1, y + 1, z), new BlockPos(x + 1, y, z - 1), new BlockPos(x + 1, y, z + 1), new BlockPos(x, y - 2, z), new BlockPos(x, y - 1, z - 1), new BlockPos(x, y - 1, z + 1), new BlockPos(x, y + 2, z), new BlockPos(x, y + 1, z - 1), new BlockPos(x, y + 1, z + 1), new BlockPos(x, y, z - 2), new BlockPos(x, y, z + 2) };
        return n;
    }
    
    private static void orientNeighbors(final UpdateNode[] src, final UpdateNode[] dst, final int heading) {
        final int[] re = RedstoneWireTurbo.reordering[heading];
        for (int i = 0; i < 24; ++i) {
            dst[i] = src[re[i]];
        }
    }
    
    private void identifyNode(final Level worldIn, final UpdateNode upd1) {
        final BlockPos pos = upd1.self;
        final BlockState oldState = worldIn.getBlockState(pos);
        upd1.currentState = oldState;
        final Block block = oldState.getBlock();
        if (block != this.wire) {
            upd1.type = UpdateNode.Type.OTHER;
            return;
        }
        if (!this.wire.canSurvive(null, worldIn, pos)) {
            Block.popResource(worldIn, pos, new ItemStack(Items.REDSTONE));
            worldIn.removeBlock(pos, false);
            upd1.type = UpdateNode.Type.OTHER;
            return;
        }
        upd1.type = UpdateNode.Type.REDSTONE;
    }
    
    private static int computeHeading(final int rx, final int rz) {
        final int code = rx + 1 + 3 * (rz + 1);
        switch (code) {
            case 0: {
                final int j = ThreadLocalRandom.current().nextInt(0, 1);
                return (j == 0) ? 0 : 3;
            }
            case 1: {
                return 0;
            }
            case 2: {
                final int j = ThreadLocalRandom.current().nextInt(0, 1);
                return (j != 0) ? 1 : 0;
            }
            case 3: {
                return 3;
            }
            case 4: {
                return ThreadLocalRandom.current().nextInt(0, 4);
            }
            case 5: {
                return 1;
            }
            case 6: {
                final int j = ThreadLocalRandom.current().nextInt(0, 1);
                return (j == 0) ? 2 : 3;
            }
            case 7: {
                return 2;
            }
            case 8: {
                final int j = ThreadLocalRandom.current().nextInt(0, 1);
                return (j == 0) ? 2 : 1;
            }
            default: {
                return ThreadLocalRandom.current().nextInt(0, 4);
            }
        }
    }
    
    private void updateNode(final Level worldIn, final UpdateNode upd1, final int layer) {
        final BlockPos pos = upd1.self;
        upd1.visited = true;
        final BlockState oldState = upd1.currentState;
        final BlockState newState = this.calculateCurrentChanges(worldIn, upd1);
        if (newState != oldState) {
            upd1.currentState = newState;
            this.propagateChanges(worldIn, upd1, layer);
        }
    }
    
    private void findNeighbors(final Level worldIn, final UpdateNode upd1) {
        final BlockPos pos = upd1.self;
        final BlockPos[] neighbors = computeAllNeighbors(pos);
        final UpdateNode[] neighbor_nodes = new UpdateNode[24];
        upd1.neighbor_nodes = new UpdateNode[24];
        for (int i = 0; i < 24; ++i) {
            final BlockPos pos2 = neighbors[i];
            UpdateNode upd2 = this.nodeCache.get(pos2);
            if (upd2 == null) {
                upd2 = new UpdateNode();
                upd2.self = pos2;
                upd2.parent = pos;
                this.nodeCache.put(pos2, upd2);
                this.identifyNode(worldIn, upd2);
            }
            if (RedstoneWireTurbo.update_redstone[i] || upd2.type != UpdateNode.Type.REDSTONE) {
                neighbor_nodes[i] = upd2;
            }
        }
        final boolean fromWest = neighbor_nodes[0].visited || neighbor_nodes[7].visited || neighbor_nodes[8].visited;
        final boolean fromEast = neighbor_nodes[1].visited || neighbor_nodes[12].visited || neighbor_nodes[13].visited;
        final boolean fromNorth = neighbor_nodes[4].visited || neighbor_nodes[17].visited || neighbor_nodes[20].visited;
        final boolean fromSouth = neighbor_nodes[5].visited || neighbor_nodes[18].visited || neighbor_nodes[21].visited;
        int cx = 0;
        int cz = 0;
        if (fromWest) {
            ++cx;
        }
        if (fromEast) {
            --cx;
        }
        if (fromNorth) {
            ++cz;
        }
        if (fromSouth) {
            --cz;
        }
        int heading;
        if (cx == 0 && cz == 0) {
            heading = computeHeading(upd1.xbias, upd1.zbias);
            for (int j = 0; j < 24; ++j) {
                final UpdateNode nn = neighbor_nodes[j];
                if (nn != null) {
                    nn.xbias = upd1.xbias;
                    nn.zbias = upd1.zbias;
                }
            }
        }
        else {
            if (cx != 0 && cz != 0) {
                if (upd1.xbias != 0) {
                    cz = 0;
                }
                if (upd1.zbias != 0) {
                    cx = 0;
                }
            }
            heading = computeHeading(cx, cz);
            for (int j = 0; j < 24; ++j) {
                final UpdateNode nn = neighbor_nodes[j];
                if (nn != null) {
                    nn.xbias = cx;
                    nn.zbias = cz;
                }
            }
        }
        orientNeighbors(neighbor_nodes, upd1.neighbor_nodes, heading);
    }
    
    private void propagateChanges(final Level worldIn, final UpdateNode upd1, final int layer) {
        if (upd1.neighbor_nodes == null) {
            this.findNeighbors(worldIn, upd1);
        }
        final BlockPos pos = upd1.self;
        final int layer2 = layer + 1;
        for (int i = 0; i < 24; ++i) {
            final UpdateNode upd2 = upd1.neighbor_nodes[i];
            if (upd2 != null && layer2 > upd2.layer) {
                upd2.layer = layer2;
                this.updateQueue1.add(upd2);
                upd2.parent = pos;
            }
        }
        final int layer3 = layer + 2;
        for (int j = 0; j < 4; ++j) {
            final UpdateNode upd3 = upd1.neighbor_nodes[j];
            if (upd3 != null && layer3 > upd3.layer) {
                upd3.layer = layer3;
                this.updateQueue2.add(upd3);
                upd3.parent = pos;
            }
        }
    }
    
    private void shiftQueue() {
        final List<UpdateNode> t = this.updateQueue0;
        t.clear();
        this.updateQueue0 = this.updateQueue1;
        this.updateQueue1 = this.updateQueue2;
        this.updateQueue2 = t;
    }
    
    private void breadthFirstWalk(final Level worldIn) {
        this.shiftQueue();
        this.currentWalkLayer = 1;
        while (this.updateQueue0.size() > 0 || this.updateQueue1.size() > 0) {
            final List<UpdateNode> thisLayer = this.updateQueue0;
            for (final UpdateNode upd : thisLayer) {
                if (upd.type == UpdateNode.Type.REDSTONE) {
                    this.updateNode(worldIn, upd, this.currentWalkLayer);
                }
                else {
                    worldIn.getBlockState(upd.self).handleNeighborChanged(worldIn, upd.self, this.wire, null, false);
                }
            }
            this.shiftQueue();
            ++this.currentWalkLayer;
        }
        this.currentWalkLayer = 0;
    }
    
    private BlockState scheduleReentrantNeighborChanged(final Level worldIn, final BlockPos pos, final BlockState newState, final BlockPos source) {
        if (source != null) {
            UpdateNode src = this.nodeCache.get(source);
            if (src == null) {
                src = new UpdateNode();
                src.self = source;
                src.parent = source;
                src.visited = true;
                this.identifyNode(worldIn, src);
                this.nodeCache.put(source, src);
            }
        }
        UpdateNode upd = this.nodeCache.get(pos);
        if (upd == null) {
            upd = new UpdateNode();
            upd.self = pos;
            upd.parent = pos;
            upd.visited = true;
            this.identifyNode(worldIn, upd);
            this.nodeCache.put(pos, upd);
        }
        upd.currentState = newState;
        if (upd.neighbor_nodes != null) {
            for (int i = 0; i < 24; ++i) {
                final UpdateNode upd2 = upd.neighbor_nodes[i];
                if (upd2 != null) {
                    upd2.type = UpdateNode.Type.UNKNOWN;
                    upd2.currentState = null;
                    this.identifyNode(worldIn, upd2);
                }
            }
        }
        this.propagateChanges(worldIn, upd, this.currentWalkLayer);
        return newState;
    }
    
    public BlockState updateSurroundingRedstone(final Level worldIn, final BlockPos pos, final BlockState state, final BlockPos source) {
        final BlockState newState = this.wire.calculateCurrentChanges(worldIn, pos, state);
        if (newState == state) {
            return state;
        }
        if (this.currentWalkLayer > 0 || this.nodeCache.size() > 0) {
            return this.scheduleReentrantNeighborChanged(worldIn, pos, newState, source);
        }
        if (source != null) {
            final UpdateNode src = new UpdateNode();
            src.self = source;
            src.parent = source;
            src.visited = true;
            this.nodeCache.put(source, src);
            this.identifyNode(worldIn, src);
        }
        final UpdateNode upd = new UpdateNode();
        upd.self = pos;
        upd.parent = ((source != null) ? source : pos);
        upd.currentState = newState;
        upd.type = UpdateNode.Type.REDSTONE;
        upd.visited = true;
        this.nodeCache.put(pos, upd);
        this.propagateChanges(worldIn, upd, 0);
        this.breadthFirstWalk(worldIn);
        this.nodeCache.clear();
        return newState;
    }
    
    private BlockState calculateCurrentChanges(final Level worldIn, final UpdateNode upd) {
        BlockState state = upd.currentState;
        final int i = state.getValue((Property<Integer>)RedStoneWireBlock.POWER);
        int j = 0;
        j = getMaxCurrentStrength(upd, j);
        int l = 0;
        final int k = this.wire.getBlockSignal(worldIn, upd.self);
        if (k < 15) {
            if (upd.neighbor_nodes == null) {
                this.findNeighbors(worldIn, upd);
            }
            final UpdateNode center_up = upd.neighbor_nodes[1];
            final boolean center_up_is_cube = center_up.currentState.isRedstoneConductor(worldIn, center_up.self);
            for (int m = 0; m < 4; ++m) {
                final int n = RedstoneWireTurbo.rs_neighbors[m];
                final UpdateNode neighbor = upd.neighbor_nodes[n];
                l = getMaxCurrentStrength(neighbor, l);
                final boolean neighbor_is_cube = neighbor.currentState.isRedstoneConductor(worldIn, neighbor.self);
                if (!neighbor_is_cube) {
                    final UpdateNode neighbor_down = upd.neighbor_nodes[RedstoneWireTurbo.rs_neighbors_dn[m]];
                    l = getMaxCurrentStrength(neighbor_down, l);
                }
                else if (!center_up_is_cube) {
                    final UpdateNode neighbor_up = upd.neighbor_nodes[RedstoneWireTurbo.rs_neighbors_up[m]];
                    l = getMaxCurrentStrength(neighbor_up, l);
                }
            }
        }
        j = l - 1;
        if (k > j) {
            j = k;
        }
        if (i != j) {
            final BlockRedstoneEvent event = new BlockRedstoneEvent(CraftBlock.at(worldIn, upd.self), i, j);
            worldIn.getCraftServer().getPluginManager().callEvent(event);
            j = event.getNewCurrent();
        }
        if (i != j) {
            final BlockPos pos = new BlockPos(upd.self.getX(), upd.self.getY(), upd.self.getZ());
            if (this.wire.canSurvive(null, worldIn, pos)) {
                state = ((StateHolder<O, BlockState>)state).setValue((Property<Comparable>)RedStoneWireBlock.POWER, j);
                if (worldIn.setBlock(upd.self, state, 18)) {
                    this.updateNeighborShapes(worldIn, upd.self, state);
                }
            }
        }
        return state;
    }
    
    public void updateNeighborShapes(final Level level, final BlockPos pos, final BlockState state) {
        state.updateIndirectNeighbourShapes(level, pos, 18);
        for (final Direction dir : RedstoneWireTurbo.UPDATE_SHAPE_ORDER) {
            final BlockPos neighborPos = pos.relative(dir);
            final BlockState neighborState = level.getBlockState(neighborPos);
            final BlockState newState = neighborState.updateShape(level, level, neighborPos, dir.getOpposite(), pos, state, level.getRandom());
            Block.updateOrDestroy(neighborState, newState, level, neighborPos, 2);
        }
    }
    
    private static int getMaxCurrentStrength(final UpdateNode upd, final int strength) {
        if (upd.type != UpdateNode.Type.REDSTONE) {
            return strength;
        }
        final int i = upd.currentState.getValue((Property<Integer>)RedStoneWireBlock.POWER);
        return (i > strength) ? i : strength;
    }
    
    static {
        update_redstone = new boolean[] { true, true, false, false, true, true, false, true, true, false, false, false, true, true, false, false, false, true, true, false, true, true, false, false };
        forward_is_north = new int[] { 2, 3, 16, 19, 0, 4, 1, 5, 7, 8, 17, 20, 12, 13, 18, 21, 6, 9, 22, 14, 11, 10, 23, 15 };
        forward_is_east = new int[] { 2, 3, 16, 19, 4, 1, 5, 0, 17, 20, 12, 13, 18, 21, 7, 8, 22, 14, 11, 15, 23, 9, 6, 10 };
        forward_is_south = new int[] { 2, 3, 16, 19, 1, 5, 0, 4, 12, 13, 18, 21, 7, 8, 17, 20, 11, 15, 23, 10, 6, 14, 22, 9 };
        forward_is_west = new int[] { 2, 3, 16, 19, 5, 0, 4, 1, 18, 21, 7, 8, 17, 20, 12, 13, 23, 10, 6, 9, 22, 15, 11, 14 };
        reordering = new int[][] { RedstoneWireTurbo.forward_is_north, RedstoneWireTurbo.forward_is_east, RedstoneWireTurbo.forward_is_south, RedstoneWireTurbo.forward_is_west };
        rs_neighbors = new int[] { 4, 5, 6, 7 };
        rs_neighbors_up = new int[] { 9, 11, 13, 15 };
        rs_neighbors_dn = new int[] { 8, 10, 12, 14 };
        UPDATE_SHAPE_ORDER = new Direction[] { Direction.WEST, Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.DOWN, Direction.UP };
    }
    
    private static class UpdateNode
    {
        BlockState currentState;
        UpdateNode[] neighbor_nodes;
        BlockPos self;
        BlockPos parent;
        Type type;
        int layer;
        boolean visited;
        int xbias;
        int zbias;
        
        private UpdateNode() {
            this.type = Type.UNKNOWN;
        }
        
        public enum Type
        {
            UNKNOWN, 
            REDSTONE, 
            OTHER;
        }
    }
}
