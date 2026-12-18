// 
// Decompiled by Procyon v0.6.0
// 

package alternate.current.wire;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import java.util.Iterator;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.redstone.InstantNeighborUpdater;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.world.level.redstone.NeighborUpdater;
import java.util.Queue;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import net.minecraft.server.level.ServerLevel;

public class WireHandler
{
    static final int[] FLOW_IN_TO_FLOW_OUT;
    static final int[] SHAPE_UPDATE_ORDER;
    private static final int POWER_MIN = 0;
    private static final int POWER_MAX = 15;
    private static final int POWER_STEP = 1;
    private final ServerLevel level;
    private final Long2ObjectMap<Node> nodes;
    private final Queue<WireNode> search;
    private final Queue<Node> updates;
    private final NeighborUpdater neighborUpdater;
    private Node[] nodeCache;
    private int nodeCount;
    private boolean updating;
    private UpdateOrder updateOrder;
    
    public WireHandler(final ServerLevel level) {
        this.level = level;
        this.nodes = new Long2ObjectOpenHashMap<Node>();
        this.search = new SimpleQueue();
        this.updates = new PriorityQueue();
        this.neighborUpdater = new InstantNeighborUpdater(this.level);
        this.nodeCache = new Node[16];
        this.fillNodeCache(0, 16);
    }
    
    private Node getOrAddNode(final BlockPos pos) {
        return this.getOrAddNode(pos, null);
    }
    
    private Node getOrAddNode(final BlockPos pos, final BlockState state) {
        return this.nodes.compute(pos.asLong(), (key, node) -> {
            if (node == null) {
                return this.getNextNode(pos, (state != null) ? state : this.level.getBlockState(pos));
            }
            else if (node.invalid) {
                return this.revalidateNode(node);
            }
            else {
                return node;
            }
        });
    }
    
    private Node removeNode(final BlockPos pos) {
        return this.nodes.remove(pos.asLong());
    }
    
    private Node getNextNode(final BlockPos pos, final BlockState state) {
        return state.is(Blocks.REDSTONE_WIRE) ? new WireNode(this.level, pos, state) : this.getNextNode().set(pos, state, true);
    }
    
    private Node getNextNode() {
        if (this.nodeCount == this.nodeCache.length) {
            this.increaseNodeCache();
        }
        return this.nodeCache[this.nodeCount++];
    }
    
    private void increaseNodeCache() {
        final Node[] oldCache = this.nodeCache;
        this.nodeCache = new Node[oldCache.length << 1];
        for (int index = 0; index < oldCache.length; ++index) {
            this.nodeCache[index] = oldCache[index];
        }
        this.fillNodeCache(oldCache.length, this.nodeCache.length);
    }
    
    private void fillNodeCache(final int start, final int end) {
        for (int index = start; index < end; ++index) {
            this.nodeCache[index] = new Node(this.level);
        }
    }
    
    private Node revalidateNode(final Node node) {
        if (!node.invalid) {
            return node;
        }
        final BlockPos pos = node.pos;
        final BlockState state = this.level.getBlockState(pos);
        final boolean wasWire = node.isWire();
        final boolean isWire = state.is(Blocks.REDSTONE_WIRE);
        if (wasWire != isWire) {
            return this.getNextNode(pos, state);
        }
        node.invalid = false;
        if (isWire) {
            final WireNode wire = node.asWire();
            wire.root = false;
            wire.discovered = false;
            wire.searched = false;
        }
        else {
            node.set(pos, state, false);
        }
        return node;
    }
    
    private Node getNeighbor(final Node node, final int iDir) {
        Node neighbor = node.neighbors[iDir];
        if (neighbor == null || neighbor.invalid) {
            final Direction dir = Directions.ALL[iDir];
            final BlockPos pos = node.pos.relative(dir);
            final Node oldNeighbor = neighbor;
            neighbor = this.getOrAddNode(pos);
            if (neighbor != oldNeighbor) {
                final int iOpp = Directions.iOpposite(iDir);
                node.neighbors[iDir] = neighbor;
                neighbor.neighbors[iOpp] = node;
            }
        }
        return neighbor;
    }
    
    public boolean onWireUpdated(final BlockPos pos, final BlockState state, final Orientation orientation) {
        final Node node = this.getOrAddNode(pos, state);
        if (!node.isWire()) {
            return false;
        }
        final WireNode wire = node.asWire();
        this.invalidate();
        this.revalidateNode(wire);
        this.findRoots(wire, orientation);
        this.tryUpdate();
        return true;
    }
    
    public void onWireAdded(final BlockPos pos, final BlockState state) {
        final Node node = this.getOrAddNode(pos, state);
        if (!node.isWire()) {
            return;
        }
        final WireNode wire = node.asWire();
        wire.added = true;
        this.invalidate();
        this.revalidateNode(wire);
        this.findRoot(wire);
        this.tryUpdate();
    }
    
    public void onWireRemoved(final BlockPos pos, final BlockState state) {
        final Node node = this.removeNode(pos);
        WireNode wire;
        if (node == null || !node.isWire()) {
            wire = new WireNode(this.level, pos, state);
        }
        else {
            wire = node.asWire();
        }
        wire.invalid = true;
        wire.removed = true;
        if (this.updating && wire.shouldBreak) {
            return;
        }
        this.invalidate();
        this.revalidateNode(wire);
        this.findRoot(wire);
        this.tryUpdate();
    }
    
    private void invalidate() {
        if (this.updating && !this.nodes.isEmpty()) {
            final Iterator<Long2ObjectMap.Entry<Node>> it = Long2ObjectMaps.fastIterator(this.nodes);
            while (it.hasNext()) {
                final Long2ObjectMap.Entry<Node> entry = it.next();
                final Node node = entry.getValue();
                node.invalid = true;
            }
        }
        this.updateOrder = UpdateOrder.VALUES[this.level.paperConfig().misc.alternateCurrentUpdateOrder.ordinal()];
    }
    
    private void findRoots(final WireNode wire, final Orientation orientation) {
        int iDirBias = -1;
        if (orientation != null) {
            final Direction dir = orientation.getFront().getAxis().isHorizontal() ? orientation.getFront() : orientation.getUp();
            iDirBias = Directions.index(dir);
        }
        this.findRoot(wire, iDirBias);
        if (!wire.searched) {
            return;
        }
        if (orientation == null) {
            for (final int iDir : this.updateOrder.directNeighbors(wire.iFlowDir)) {
                this.findRootsAround(wire, iDir);
            }
        }
        else {
            this.findRootsAround(wire, Directions.index(orientation.getFront().getOpposite()));
        }
    }
    
    private void findRootsAround(final WireNode wire, final int iDir) {
        final Node node = this.getNeighbor(wire, iDir);
        if (node.isConductor() || node.isSignalSource()) {
            for (final int iSide : this.updateOrder.cardinalNeighbors(wire.iFlowDir)) {
                final Node neighbor = this.getNeighbor(node, iSide);
                if (neighbor.isWire()) {
                    this.findRoot(neighbor.asWire(), iSide);
                }
            }
        }
    }
    
    private void findRoot(final WireNode wire) {
        this.findRoot(wire, -1);
    }
    
    private void findRoot(final WireNode wire, final int iDiscoveryDir) {
        if (wire.discovered) {
            return;
        }
        this.discover(wire);
        this.findExternalPower(wire);
        this.findPower(wire, false);
        if (this.needsUpdate(wire)) {
            this.searchRoot(wire, iDiscoveryDir);
        }
    }
    
    private void discover(final WireNode wire) {
        if (wire.discovered) {
            return;
        }
        wire.discovered = true;
        wire.searched = false;
        if (!wire.removed && !wire.shouldBreak && !wire.state.canSurvive(this.level, wire.pos)) {
            wire.shouldBreak = true;
        }
        wire.virtualPower = wire.currentPower;
        wire.externalPower = -1;
        wire.connections.set(this::getNeighbor);
    }
    
    private void findPower(final WireNode wire, final boolean ignoreSearched) {
        wire.virtualPower = wire.externalPower;
        wire.flowIn = 0;
        if (wire.removed || wire.shouldBreak) {
            return;
        }
        if (wire.externalPower < 14) {
            this.findWirePower(wire, ignoreSearched);
        }
    }
    
    private void findWirePower(final WireNode wire, final boolean ignoreSearched) {
        wire.connections.forEach(connection -> {
            if (!(!connection.accept)) {
                final WireNode neighbor = connection.wire;
                if (!ignoreSearched || !neighbor.searched) {
                    final int power = Math.max(0, neighbor.virtualPower - 1);
                    final int iOpp = Directions.iOpposite(connection.iDir);
                    wire.offerPower(power, iOpp);
                }
            }
        });
    }
    
    private void findExternalPower(final WireNode wire) {
        if (wire.removed || wire.shouldBreak || wire.externalPower >= 0) {
            return;
        }
        wire.externalPower = this.getExternalPower(wire);
        if (wire.externalPower > wire.virtualPower) {
            wire.virtualPower = wire.externalPower;
        }
    }
    
    private int getExternalPower(final WireNode wire) {
        int power = 0;
        for (int iDir = 0; iDir < Directions.ALL.length; ++iDir) {
            final Node neighbor = this.getNeighbor(wire, iDir);
            if (!neighbor.isWire()) {
                if (neighbor.isConductor()) {
                    power = Math.max(power, this.getDirectSignalTo(wire, neighbor));
                }
                if (neighbor.isSignalSource()) {
                    power = Math.max(power, neighbor.state.getSignal(this.level, neighbor.pos, Directions.ALL[iDir]));
                }
                if (power >= 15) {
                    return 15;
                }
            }
        }
        return power;
    }
    
    private int getDirectSignalTo(final WireNode wire, final Node node) {
        int power = 0;
        for (int iDir = 0; iDir < Directions.ALL.length; ++iDir) {
            final Node neighbor = this.getNeighbor(node, iDir);
            if (neighbor.isSignalSource()) {
                power = Math.max(power, neighbor.state.getDirectSignal(this.level, neighbor.pos, Directions.ALL[iDir]));
                if (power >= 15) {
                    return 15;
                }
            }
        }
        return power;
    }
    
    private boolean needsUpdate(final WireNode wire) {
        return wire.removed || wire.shouldBreak || wire.virtualPower != wire.currentPower;
    }
    
    private void searchRoot(final WireNode wire, int iBackupFlowDir) {
        if (wire.connections.iFlowDir >= 0) {
            iBackupFlowDir = wire.connections.iFlowDir;
        }
        else if (iBackupFlowDir < 0) {
            iBackupFlowDir = 0;
        }
        this.search(wire, true, iBackupFlowDir);
    }
    
    private void search(final WireNode wire, final boolean root, final int iBackupFlowDir) {
        this.search.offer(wire);
        wire.root = root;
        wire.searched = true;
        wire.iFlowDir = iBackupFlowDir;
    }
    
    private void tryUpdate() {
        if (!this.search.isEmpty()) {
            this.update();
        }
        if (!this.updating) {
            this.nodes.clear();
            this.nodeCount = 0;
        }
    }
    
    private void update() {
        this.searchNetwork();
        this.depowerNetwork();
        try {
            this.powerNetwork();
        }
        catch (final Throwable t) {
            this.updating = false;
            throw t;
        }
    }
    
    private void searchNetwork() {
        for (final WireNode wire : this.search) {
            wire.connections.forEach(connection -> {
                if (!(!connection.offer)) {
                    final WireNode neighbor = connection.wire;
                    if (!neighbor.searched) {
                        this.discover(neighbor);
                        this.findPower(neighbor, false);
                        if (neighbor.virtualPower < neighbor.currentPower) {
                            this.findExternalPower(neighbor);
                        }
                        if (this.needsUpdate(neighbor)) {
                            this.search(neighbor, false, connection.iDir);
                        }
                    }
                }
            }, this.updateOrder, wire.iFlowDir);
        }
    }
    
    private void depowerNetwork() {
        while (!this.search.isEmpty()) {
            final WireNode wire = this.search.poll();
            this.findPower(wire, true);
            if (wire.root || wire.removed || wire.shouldBreak || wire.virtualPower > 0) {
                this.queueWire(wire);
            }
            else {
                final WireNode wireNode = wire;
                --wireNode.virtualPower;
            }
        }
    }
    
    private void powerNetwork() {
        if (this.updating) {
            return;
        }
        this.updating = true;
        while (!this.updates.isEmpty()) {
            final Node node = this.updates.poll();
            if (node.isWire()) {
                final WireNode wire = node.asWire();
                if (!this.needsUpdate(wire)) {
                    continue;
                }
                this.findPowerFlow(wire);
                this.transmitPower(wire);
                if (!wire.setPower()) {
                    continue;
                }
                this.queueNeighbors(wire);
                this.updateNeighborShapes(wire);
            }
            else {
                final WireNode neighborWire = node.neighborWire;
                if (neighborWire == null) {
                    continue;
                }
                final BlockPos neighborPos = neighborWire.pos;
                final Block neighborBlock = neighborWire.state.getBlock();
                this.updateBlock(node, neighborPos, neighborBlock);
            }
        }
        this.updating = false;
    }
    
    private void findPowerFlow(final WireNode wire) {
        final int flow = WireHandler.FLOW_IN_TO_FLOW_OUT[wire.flowIn];
        if (flow >= 0) {
            wire.iFlowDir = flow;
        }
        else if (wire.connections.iFlowDir >= 0) {
            wire.iFlowDir = wire.connections.iFlowDir;
        }
    }
    
    private void transmitPower(final WireNode wire) {
        wire.connections.forEach(connection -> {
            if (!(!connection.offer)) {
                final WireNode neighbor = connection.wire;
                final int power = Math.max(0, wire.virtualPower - 1);
                final int iDir = connection.iDir;
                if (neighbor.offerPower(power, iDir)) {
                    this.queueWire(neighbor);
                }
            }
        }, this.updateOrder, wire.iFlowDir);
    }
    
    private void updateNeighborShapes(final WireNode wire) {
        final BlockPos wirePos = wire.pos;
        final BlockState wireState = wire.state;
        for (final int iDir : WireHandler.SHAPE_UPDATE_ORDER) {
            final Node neighbor = this.getNeighbor(wire, iDir);
            if (!neighbor.isWire() && !neighbor.state.isAir()) {
                final int iOpp = Directions.iOpposite(iDir);
                final Direction opp = Directions.ALL[iOpp];
                this.updateShape(neighbor, opp, wirePos, wireState);
            }
        }
    }
    
    private void updateShape(final Node node, final Direction dir, final BlockPos neighborPos, final BlockState neighborState) {
        this.neighborUpdater.shapeUpdate(dir, neighborState, node.pos, neighborPos, 2, 512);
    }
    
    private void queueNeighbors(final WireNode wire) {
        this.updateOrder.forEachNeighbor(this::getNeighbor, wire, wire.iFlowDir, neighbor -> this.queueNeighbor(neighbor, wire));
    }
    
    private void queueNeighbor(final Node node, final WireNode neighborWire) {
        if (!node.isWire() && !node.state.isAir()) {
            node.neighborWire = neighborWire;
            this.updates.offer(node);
        }
    }
    
    private void queueWire(final WireNode wire) {
        if (this.needsUpdate(wire)) {
            this.updates.offer(wire);
        }
        else {
            this.findPowerFlow(wire);
            this.transmitPower(wire);
        }
    }
    
    private void updateBlock(final Node node, final BlockPos neighborPos, final Block neighborBlock) {
        this.neighborUpdater.neighborChanged(node.pos, neighborBlock, null);
    }
    
    static {
        FLOW_IN_TO_FLOW_OUT = new int[] { -1, 0, 1, 1, 2, -1, 2, 1, 3, 0, -1, 0, 3, 3, 2, -1 };
        SHAPE_UPDATE_ORDER = new int[] { 0, 2, 1, 3, 4, 5 };
    }
    
    public static class Directions
    {
        public static final Direction[] ALL;
        public static final Direction[] HORIZONTAL;
        public static final int WEST = 0;
        public static final int NORTH = 1;
        public static final int EAST = 2;
        public static final int SOUTH = 3;
        public static final int DOWN = 4;
        public static final int UP = 5;
        
        public static int iOpposite(final int iDir) {
            return iDir ^ 2 >>> (iDir >>> 2);
        }
        
        public static int index(final Direction dir) {
            for (int i = 0; i < Directions.ALL.length; ++i) {
                if (dir == Directions.ALL[i]) {
                    return i;
                }
            }
            return -1;
        }
        
        static {
            ALL = new Direction[] { Direction.WEST, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.DOWN, Direction.UP };
            HORIZONTAL = new Direction[] { Direction.WEST, Direction.NORTH, Direction.EAST, Direction.SOUTH };
        }
    }
    
    @FunctionalInterface
    public interface NodeProvider
    {
        Node getNeighbor(final Node p0, final int p1);
    }
}
