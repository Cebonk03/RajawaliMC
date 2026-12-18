/*
 * Decompiled with CFR 0.152.
 */
package alternate.current.wire;

import alternate.current.wire.Node;
import alternate.current.wire.PriorityQueue;
import alternate.current.wire.SimpleQueue;
import alternate.current.wire.UpdateOrder;
import alternate.current.wire.WireNode;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMaps;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Queue;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.InstantNeighborUpdater;
import net.minecraft.world.level.redstone.NeighborUpdater;
import net.minecraft.world.level.redstone.Orientation;

public class WireHandler {
    static final int[] FLOW_IN_TO_FLOW_OUT = new int[]{-1, 0, 1, 1, 2, -1, 2, 1, 3, 0, -1, 0, 3, 3, 2, -1};
    static final int[] SHAPE_UPDATE_ORDER = new int[]{0, 2, 1, 3, 4, 5};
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
    private static transient /* synthetic */ String cLZOFMtTld = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public WireHandler(ServerLevel level) {
        this.level = level;
        this.nodes = new Long2ObjectOpenHashMap<Node>();
        this.search = new SimpleQueue();
        this.updates = new PriorityQueue();
        this.neighborUpdater = new InstantNeighborUpdater(this.level);
        this.nodeCache = new Node[16];
        this.fillNodeCache(0, 16);
    }

    private Node getOrAddNode(BlockPos pos) {
        return this.getOrAddNode(pos, null);
    }

    private Node getOrAddNode(BlockPos pos, BlockState state) {
        return this.nodes.compute(pos.asLong(), (key, node) -> {
            if (node == null) {
                return this.getNextNode(pos, state != null ? state : this.level.getBlockState(pos));
            }
            if (node.invalid) {
                return this.revalidateNode((Node)node);
            }
            return node;
        });
    }

    private Node removeNode(BlockPos pos) {
        return (Node)this.nodes.remove(pos.asLong());
    }

    private Node getNextNode(BlockPos pos, BlockState state) {
        return state.is(Blocks.REDSTONE_WIRE) ? new WireNode(this.level, pos, state) : this.getNextNode().set(pos, state, true);
    }

    private Node getNextNode() {
        if (this.nodeCount == this.nodeCache.length) {
            this.increaseNodeCache();
        }
        return this.nodeCache[this.nodeCount++];
    }

    private void increaseNodeCache() {
        Node[] oldCache = this.nodeCache;
        this.nodeCache = new Node[oldCache.length << 1];
        for (int index = 0; index < oldCache.length; ++index) {
            this.nodeCache[index] = oldCache[index];
        }
        this.fillNodeCache(oldCache.length, this.nodeCache.length);
    }

    private void fillNodeCache(int start, int end) {
        for (int index = start; index < end; ++index) {
            this.nodeCache[index] = new Node(this.level);
        }
    }

    private Node revalidateNode(Node node) {
        boolean isWire;
        if (!node.invalid) {
            return node;
        }
        BlockPos pos = node.pos;
        BlockState state = this.level.getBlockState(pos);
        boolean wasWire = node.isWire();
        if (wasWire != (isWire = state.is(Blocks.REDSTONE_WIRE))) {
            return this.getNextNode(pos, state);
        }
        node.invalid = false;
        if (isWire) {
            WireNode wire = node.asWire();
            wire.root = false;
            wire.discovered = false;
            wire.searched = false;
        } else {
            node.set(pos, state, false);
        }
        return node;
    }

    private Node getNeighbor(Node node, int iDir) {
        Node neighbor = node.neighbors[iDir];
        if (neighbor == null || neighbor.invalid) {
            Direction dir = Directions.ALL[iDir];
            BlockPos pos = node.pos.relative(dir);
            Node oldNeighbor = neighbor;
            neighbor = this.getOrAddNode(pos);
            if (neighbor != oldNeighbor) {
                int iOpp = Directions.iOpposite(iDir);
                node.neighbors[iDir] = neighbor;
                neighbor.neighbors[iOpp] = node;
            }
        }
        return neighbor;
    }

    public boolean onWireUpdated(BlockPos pos, BlockState state, Orientation orientation) {
        Node node = this.getOrAddNode(pos, state);
        if (!node.isWire()) {
            return false;
        }
        WireNode wire = node.asWire();
        this.invalidate();
        this.revalidateNode(wire);
        this.findRoots(wire, orientation);
        this.tryUpdate();
        return true;
    }

    public void onWireAdded(BlockPos pos, BlockState state) {
        Node node = this.getOrAddNode(pos, state);
        if (!node.isWire()) {
            return;
        }
        WireNode wire = node.asWire();
        wire.added = true;
        this.invalidate();
        this.revalidateNode(wire);
        this.findRoot(wire);
        this.tryUpdate();
    }

    public void onWireRemoved(BlockPos pos, BlockState state) {
        Node node = this.removeNode(pos);
        WireNode wire = node == null || !node.isWire() ? new WireNode(this.level, pos, state) : node.asWire();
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
            ObjectIterator<Long2ObjectMap.Entry<Node>> it = Long2ObjectMaps.fastIterator(this.nodes);
            while (it.hasNext()) {
                Long2ObjectMap.Entry entry = (Long2ObjectMap.Entry)it.next();
                Node node = (Node)entry.getValue();
                node.invalid = true;
            }
        }
        this.updateOrder = UpdateOrder.VALUES[this.level.paperConfig().misc.alternateCurrentUpdateOrder.ordinal()];
    }

    private void findRoots(WireNode wire, Orientation orientation) {
        int iDirBias = -1;
        if (orientation != null) {
            Direction dir = orientation.getFront().getAxis().isHorizontal() ? orientation.getFront() : orientation.getUp();
            iDirBias = Directions.index(dir);
        }
        this.findRoot(wire, iDirBias);
        if (!wire.searched) {
            return;
        }
        if (orientation == null) {
            for (int iDir : this.updateOrder.directNeighbors(wire.iFlowDir)) {
                this.findRootsAround(wire, iDir);
            }
        } else {
            this.findRootsAround(wire, Directions.index(orientation.getFront().getOpposite()));
        }
    }

    private void findRootsAround(WireNode wire, int iDir) {
        Node node = this.getNeighbor(wire, iDir);
        if (node.isConductor() || node.isSignalSource()) {
            for (int iSide : this.updateOrder.cardinalNeighbors(wire.iFlowDir)) {
                Node neighbor = this.getNeighbor(node, iSide);
                if (!neighbor.isWire()) continue;
                this.findRoot(neighbor.asWire(), iSide);
            }
        }
    }

    private void findRoot(WireNode wire) {
        this.findRoot(wire, -1);
    }

    private void findRoot(WireNode wire, int iDiscoveryDir) {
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

    private void discover(WireNode wire) {
        if (wire.discovered) {
            return;
        }
        wire.discovered = true;
        wire.searched = false;
        if (!(wire.removed || wire.shouldBreak || wire.state.canSurvive(this.level, wire.pos))) {
            wire.shouldBreak = true;
        }
        wire.virtualPower = wire.currentPower;
        wire.externalPower = -1;
        wire.connections.set(this::getNeighbor);
    }

    private void findPower(WireNode wire, boolean ignoreSearched) {
        wire.virtualPower = wire.externalPower;
        wire.flowIn = 0;
        if (wire.removed || wire.shouldBreak) {
            return;
        }
        if (wire.externalPower < 14) {
            this.findWirePower(wire, ignoreSearched);
        }
    }

    private void findWirePower(WireNode wire, boolean ignoreSearched) {
        wire.connections.forEach(connection -> {
            if (!connection.accept) {
                return;
            }
            WireNode neighbor = connection.wire;
            if (!ignoreSearched || !neighbor.searched) {
                int power = Math.max(0, neighbor.virtualPower - 1);
                int iOpp = Directions.iOpposite(connection.iDir);
                wire.offerPower(power, iOpp);
            }
        });
    }

    private void findExternalPower(WireNode wire) {
        if (wire.removed || wire.shouldBreak || wire.externalPower >= 0) {
            return;
        }
        wire.externalPower = this.getExternalPower(wire);
        if (wire.externalPower > wire.virtualPower) {
            wire.virtualPower = wire.externalPower;
        }
    }

    private int getExternalPower(WireNode wire) {
        int power = 0;
        for (int iDir = 0; iDir < Directions.ALL.length; ++iDir) {
            Node neighbor = this.getNeighbor(wire, iDir);
            if (neighbor.isWire()) continue;
            if (neighbor.isConductor()) {
                power = Math.max(power, this.getDirectSignalTo(wire, neighbor));
            }
            if (neighbor.isSignalSource()) {
                power = Math.max(power, neighbor.state.getSignal(this.level, neighbor.pos, Directions.ALL[iDir]));
            }
            if (power < 15) continue;
            return 15;
        }
        return power;
    }

    private int getDirectSignalTo(WireNode wire, Node node) {
        int power = 0;
        for (int iDir = 0; iDir < Directions.ALL.length; ++iDir) {
            Node neighbor = this.getNeighbor(node, iDir);
            if (!neighbor.isSignalSource() || (power = Math.max(power, neighbor.state.getDirectSignal(this.level, neighbor.pos, Directions.ALL[iDir]))) < 15) continue;
            return 15;
        }
        return power;
    }

    private boolean needsUpdate(WireNode wire) {
        return wire.removed || wire.shouldBreak || wire.virtualPower != wire.currentPower;
    }

    private void searchRoot(WireNode wire, int iBackupFlowDir) {
        if (wire.connections.iFlowDir >= 0) {
            iBackupFlowDir = wire.connections.iFlowDir;
        } else if (iBackupFlowDir < 0) {
            iBackupFlowDir = 0;
        }
        this.search(wire, true, iBackupFlowDir);
    }

    private void search(WireNode wire, boolean root, int iBackupFlowDir) {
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
        catch (Throwable t) {
            this.updating = false;
            throw t;
        }
    }

    private void searchNetwork() {
        for (WireNode wire : this.search) {
            wire.connections.forEach(connection -> {
                if (!connection.offer) {
                    return;
                }
                WireNode neighbor = connection.wire;
                if (neighbor.searched) {
                    return;
                }
                this.discover(neighbor);
                this.findPower(neighbor, false);
                if (neighbor.virtualPower < neighbor.currentPower) {
                    this.findExternalPower(neighbor);
                }
                if (this.needsUpdate(neighbor)) {
                    this.search(neighbor, false, connection.iDir);
                }
            }, this.updateOrder, wire.iFlowDir);
        }
    }

    private void depowerNetwork() {
        while (!this.search.isEmpty()) {
            WireNode wire = this.search.poll();
            this.findPower(wire, true);
            if (wire.root || wire.removed || wire.shouldBreak || wire.virtualPower > 0) {
                this.queueWire(wire);
                continue;
            }
            --wire.virtualPower;
        }
    }

    private void powerNetwork() {
        if (this.updating) {
            return;
        }
        this.updating = true;
        while (!this.updates.isEmpty()) {
            Node node = this.updates.poll();
            if (node.isWire()) {
                WireNode wire = node.asWire();
                if (!this.needsUpdate(wire)) continue;
                this.findPowerFlow(wire);
                this.transmitPower(wire);
                if (!wire.setPower()) continue;
                this.queueNeighbors(wire);
                this.updateNeighborShapes(wire);
                continue;
            }
            WireNode neighborWire = node.neighborWire;
            if (neighborWire == null) continue;
            BlockPos neighborPos = neighborWire.pos;
            Block neighborBlock = neighborWire.state.getBlock();
            this.updateBlock(node, neighborPos, neighborBlock);
        }
        this.updating = false;
    }

    private void findPowerFlow(WireNode wire) {
        int flow = FLOW_IN_TO_FLOW_OUT[wire.flowIn];
        if (flow >= 0) {
            wire.iFlowDir = flow;
        } else if (wire.connections.iFlowDir >= 0) {
            wire.iFlowDir = wire.connections.iFlowDir;
        }
    }

    private void transmitPower(WireNode wire) {
        wire.connections.forEach(connection -> {
            int iDir;
            if (!connection.offer) {
                return;
            }
            WireNode neighbor = connection.wire;
            int power = Math.max(0, wire.virtualPower - 1);
            if (neighbor.offerPower(power, iDir = connection.iDir)) {
                this.queueWire(neighbor);
            }
        }, this.updateOrder, wire.iFlowDir);
    }

    private void updateNeighborShapes(WireNode wire) {
        BlockPos wirePos = wire.pos;
        BlockState wireState = wire.state;
        for (int iDir : SHAPE_UPDATE_ORDER) {
            Node neighbor = this.getNeighbor(wire, iDir);
            if (neighbor.isWire() || neighbor.state.isAir()) continue;
            int iOpp = Directions.iOpposite(iDir);
            Direction opp = Directions.ALL[iOpp];
            this.updateShape(neighbor, opp, wirePos, wireState);
        }
    }

    private void updateShape(Node node, Direction dir, BlockPos neighborPos, BlockState neighborState) {
        this.neighborUpdater.shapeUpdate(dir, neighborState, node.pos, neighborPos, 2, 512);
    }

    private void queueNeighbors(WireNode wire) {
        this.updateOrder.forEachNeighbor(this::getNeighbor, wire, wire.iFlowDir, neighbor -> this.queueNeighbor((Node)neighbor, wire));
    }

    private void queueNeighbor(Node node, WireNode neighborWire) {
        if (!node.isWire() && !node.state.isAir()) {
            node.neighborWire = neighborWire;
            this.updates.offer(node);
        }
    }

    private void queueWire(WireNode wire) {
        if (this.needsUpdate(wire)) {
            this.updates.offer(wire);
        } else {
            this.findPowerFlow(wire);
            this.transmitPower(wire);
        }
    }

    private void updateBlock(Node node, BlockPos neighborPos, Block neighborBlock) {
        this.neighborUpdater.neighborChanged(node.pos, neighborBlock, null);
    }

    public static class Directions {
        public static final Direction[] ALL = new Direction[]{Direction.WEST, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.DOWN, Direction.UP};
        public static final Direction[] HORIZONTAL = new Direction[]{Direction.WEST, Direction.NORTH, Direction.EAST, Direction.SOUTH};
        public static final int WEST = 0;
        public static final int NORTH = 1;
        public static final int EAST = 2;
        public static final int SOUTH = 3;
        public static final int DOWN = 4;
        public static final int UP = 5;
        private static transient /* synthetic */ String sLHjHVTohV = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public static int iOpposite(int iDir) {
            return iDir ^ 2 >>> (iDir >>> 2);
        }

        public static int index(Direction dir) {
            for (int i = 0; i < ALL.length; ++i) {
                if (dir != ALL[i]) continue;
                return i;
            }
            return -1;
        }
    }

    @FunctionalInterface
    public static interface NodeProvider {
        public Node getNeighbor(Node var1, int var2);
    }
}

