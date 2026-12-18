// 
// Decompiled by Procyon v0.6.0
// 

package alternate.current.wire;

import java.util.function.Consumer;
import java.util.Arrays;

public class WireConnectionManager
{
    final WireNode owner;
    private final WireConnection[] heads;
    private WireConnection head;
    private WireConnection tail;
    int total;
    private int flowTotal;
    int iFlowDir;
    
    WireConnectionManager(final WireNode owner) {
        this.owner = owner;
        this.heads = new WireConnection[WireHandler.Directions.HORIZONTAL.length];
        this.total = 0;
        this.flowTotal = 0;
        this.iFlowDir = -1;
    }
    
    void set(final WireHandler.NodeProvider nodes) {
        if (this.total > 0) {
            this.clear();
        }
        final boolean belowIsConductor = nodes.getNeighbor(this.owner, 4).isConductor();
        final boolean aboveIsConductor = nodes.getNeighbor(this.owner, 5).isConductor();
        for (int iDir = 0; iDir < WireHandler.Directions.HORIZONTAL.length; ++iDir) {
            final Node neighbor = nodes.getNeighbor(this.owner, iDir);
            if (neighbor.isWire()) {
                this.add(neighbor.asWire(), iDir, true, true);
            }
            else {
                final boolean sideIsConductor = neighbor.isConductor();
                if (!sideIsConductor) {
                    final Node node = nodes.getNeighbor(neighbor, 4);
                    if (node.isWire()) {
                        this.add(node.asWire(), iDir, belowIsConductor, true);
                    }
                }
                if (!aboveIsConductor) {
                    final Node node = nodes.getNeighbor(neighbor, 5);
                    if (node.isWire()) {
                        this.add(node.asWire(), iDir, true, sideIsConductor);
                    }
                }
            }
        }
        if (this.total > 0) {
            this.iFlowDir = WireHandler.FLOW_IN_TO_FLOW_OUT[this.flowTotal];
        }
    }
    
    private void clear() {
        Arrays.fill(this.heads, null);
        this.head = null;
        this.tail = null;
        this.total = 0;
        this.flowTotal = 0;
        this.iFlowDir = -1;
    }
    
    private void add(final WireNode wire, final int iDir, final boolean offer, final boolean accept) {
        this.add(new WireConnection(wire, iDir, offer, accept));
    }
    
    private void add(final WireConnection connection) {
        if (this.head == null) {
            this.head = connection;
            this.tail = connection;
        }
        else {
            this.tail.next = connection;
            this.tail = connection;
        }
        ++this.total;
        if (this.heads[connection.iDir] == null) {
            this.heads[connection.iDir] = connection;
            this.flowTotal |= 1 << connection.iDir;
        }
    }
    
    void forEach(final Consumer<WireConnection> consumer) {
        for (WireConnection c = this.head; c != null; c = c.next) {
            consumer.accept(c);
        }
    }
    
    void forEach(final Consumer<WireConnection> consumer, final UpdateOrder updateOrder, final int iFlowDir) {
        for (final int iDir : updateOrder.cardinalNeighbors(iFlowDir)) {
            for (WireConnection c = this.heads[iDir]; c != null && c.iDir == iDir; c = c.next) {
                consumer.accept(c);
            }
        }
    }
}
