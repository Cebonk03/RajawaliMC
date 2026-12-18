// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.pathfinder;

import java.util.HashSet;
import net.minecraft.network.codec.StreamDecoder;
import java.util.Collection;
import net.minecraft.util.VisibleForDebug;
import java.util.Set;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class Path
{
    public static final StreamCodec<FriendlyByteBuf, Path> STREAM_CODEC;
    public final List<Node> nodes;
    private DebugData debugData;
    private int nextNodeIndex;
    private final BlockPos target;
    private final float distToTarget;
    private final boolean reached;
    
    public Path(final List<Node> nodes, final BlockPos target, final boolean reached) {
        this.nodes = nodes;
        this.target = target;
        this.distToTarget = (nodes.isEmpty() ? Float.MAX_VALUE : this.nodes.get(this.nodes.size() - 1).distanceManhattan(this.target));
        this.reached = reached;
    }
    
    public boolean isProcessed() {
        return true;
    }
    
    public void advance() {
        ++this.nextNodeIndex;
    }
    
    public boolean notStarted() {
        return this.nextNodeIndex <= 0;
    }
    
    public boolean isDone() {
        return this.nextNodeIndex >= this.nodes.size();
    }
    
    public Node getEndNode() {
        return this.nodes.isEmpty() ? null : this.nodes.get(this.nodes.size() - 1);
    }
    
    public Node getNode(final int index) {
        return this.nodes.get(index);
    }
    
    public void truncateNodes(final int length) {
        if (this.nodes.size() > length) {
            this.nodes.subList(length, this.nodes.size()).clear();
        }
    }
    
    public void replaceNode(final int index, final Node node) {
        this.nodes.set(index, node);
    }
    
    public int getNodeCount() {
        return this.nodes.size();
    }
    
    public int getNextNodeIndex() {
        return this.nextNodeIndex;
    }
    
    public void setNextNodeIndex(final int currentIndex) {
        this.nextNodeIndex = currentIndex;
    }
    
    public Vec3 getEntityPosAtNode(final Entity entity, final int index) {
        final Node node = this.nodes.get(index);
        final double d = node.x + (int)(entity.getBbWidth() + 1.0f) * 0.5;
        final double d2 = node.y;
        final double d3 = node.z + (int)(entity.getBbWidth() + 1.0f) * 0.5;
        return new Vec3(d, d2, d3);
    }
    
    public BlockPos getNodePos(final int index) {
        return this.nodes.get(index).asBlockPos();
    }
    
    public Vec3 getNextEntityPos(final Entity entity) {
        return this.getEntityPosAtNode(entity, this.nextNodeIndex);
    }
    
    public BlockPos getNextNodePos() {
        return this.nodes.get(this.nextNodeIndex).asBlockPos();
    }
    
    public Node getNextNode() {
        return this.nodes.get(this.nextNodeIndex);
    }
    
    public Node getPreviousNode() {
        return (this.nextNodeIndex > 0) ? this.nodes.get(this.nextNodeIndex - 1) : null;
    }
    
    public boolean sameAs(final Path path) {
        if (path == this) {
            return true;
        }
        if (path == null) {
            return false;
        }
        if (path.nodes.size() != this.nodes.size()) {
            return false;
        }
        for (int i = 0; i < this.nodes.size(); ++i) {
            final Node node = this.nodes.get(i);
            final Node node2 = path.nodes.get(i);
            if (node.x != node2.x || node.y != node2.y || node.z != node2.z) {
                return false;
            }
        }
        return true;
    }
    
    @Override
    public boolean equals(final Object other) {
        if (other instanceof final Path path) {
            if (this.nextNodeIndex == path.nextNodeIndex && this.debugData == path.debugData && this.reached == path.reached && this.target.equals(path.target) && this.nodes.equals(path.nodes)) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    public int hashCode() {
        return this.nextNodeIndex + this.nodes.hashCode() * 31;
    }
    
    public boolean canReach() {
        return this.reached;
    }
    
    @VisibleForDebug
    void setDebug(final Node[] openSet, final Node[] closedSet, final Set<Target> targetNodes) {
        this.debugData = new DebugData(openSet, closedSet, targetNodes);
    }
    
    public DebugData debugData() {
        return this.debugData;
    }
    
    public void writeToStream(final FriendlyByteBuf buffer) {
        if (this.debugData != null && !this.debugData.targetNodes.isEmpty()) {
            buffer.writeBoolean(this.reached);
            buffer.writeInt(this.nextNodeIndex);
            buffer.writeBlockPos(this.target);
            buffer.writeCollection(this.nodes, (buffer1, value) -> value.writeToStream(buffer1));
            this.debugData.write(buffer);
            return;
        }
        throw new IllegalStateException("Missing debug data");
    }
    
    public static Path createFromStream(final FriendlyByteBuf buffer) {
        final boolean _boolean = buffer.readBoolean();
        final int _int = buffer.readInt();
        final BlockPos blockPos = buffer.readBlockPos();
        final List<Node> list = buffer.readList(Node::createFromStream);
        final DebugData debugData = DebugData.read(buffer);
        final Path path = new Path(list, blockPos, _boolean);
        path.debugData = debugData;
        path.nextNodeIndex = _int;
        return path;
    }
    
    @Override
    public String toString() {
        return "Path(length=" + this.nodes.size();
    }
    
    public BlockPos getTarget() {
        return this.target;
    }
    
    public float getDistToTarget() {
        return this.distToTarget;
    }
    
    static Node[] readNodeArray(final FriendlyByteBuf buffer) {
        final Node[] nodes = new Node[buffer.readVarInt()];
        for (int i = 0; i < nodes.length; ++i) {
            nodes[i] = Node.createFromStream(buffer);
        }
        return nodes;
    }
    
    static void writeNodeArray(final FriendlyByteBuf buffer, final Node[] nodeArray) {
        buffer.writeVarInt(nodeArray.length);
        for (final Node node : nodeArray) {
            node.writeToStream(buffer);
        }
    }
    
    public Path copy() {
        final Path path = new Path(this.nodes, this.target, this.reached);
        path.debugData = this.debugData;
        path.nextNodeIndex = this.nextNodeIndex;
        return path;
    }
    
    static {
        STREAM_CODEC = StreamCodec.of((buffer, value) -> value.writeToStream(buffer), Path::createFromStream);
    }
    
    record DebugData(Node[] openSet, Node[] closedSet, Set<Target> targetNodes) {
        public void write(final FriendlyByteBuf buffer) {
            buffer.writeCollection(this.targetNodes, (buffer1, value) -> value.writeToStream(buffer1));
            Path.writeNodeArray(buffer, this.openSet);
            Path.writeNodeArray(buffer, this.closedSet);
        }
        
        public static DebugData read(final FriendlyByteBuf buffer) {
            final HashSet<Target> set = buffer.readCollection(HashSet::new, Target::createFromStream);
            final Node[] nodeArray = Path.readNodeArray(buffer);
            final Node[] nodeArray2 = Path.readNodeArray(buffer);
            return new DebugData(nodeArray, nodeArray2, set);
        }
    }
}
