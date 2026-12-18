// 
// Decompiled by Procyon v0.6.0
// 

package alternate.current.wire;

import java.util.function.Consumer;
import java.util.Locale;

public enum UpdateOrder permits UpdateOrder$1, UpdateOrder$2, UpdateOrder$3, UpdateOrder$4
{
    HORIZONTAL_FIRST_OUTWARD(new int[][] { { 0, 2, 1, 3, 4, 5 }, { 1, 3, 2, 0, 4, 5 }, { 2, 0, 3, 1, 4, 5 }, { 3, 1, 0, 2, 4, 5 } }, new int[][] { { 0, 2, 1, 3 }, { 1, 3, 2, 0 }, { 2, 0, 3, 1 }, { 3, 1, 0, 2 } }) {
        @Override
        public void forEachNeighbor(final WireHandler.NodeProvider nodes, final Node source, final int forward, final Consumer<Node> action) {
            final int rightward = forward + 1 & 0x3;
            final int backward = forward + 2 & 0x3;
            final int leftward = forward + 3 & 0x3;
            final int downward = 4;
            final int upward = 5;
            final Node front = nodes.getNeighbor(source, forward);
            final Node right = nodes.getNeighbor(source, rightward);
            final Node back = nodes.getNeighbor(source, backward);
            final Node left = nodes.getNeighbor(source, leftward);
            final Node below = nodes.getNeighbor(source, downward);
            final Node above = nodes.getNeighbor(source, upward);
            action.accept(front);
            action.accept(back);
            action.accept(right);
            action.accept(left);
            action.accept(below);
            action.accept(above);
            action.accept(nodes.getNeighbor(front, rightward));
            action.accept(nodes.getNeighbor(back, leftward));
            action.accept(nodes.getNeighbor(front, leftward));
            action.accept(nodes.getNeighbor(back, rightward));
            action.accept(nodes.getNeighbor(front, downward));
            action.accept(nodes.getNeighbor(back, upward));
            action.accept(nodes.getNeighbor(front, upward));
            action.accept(nodes.getNeighbor(back, downward));
            action.accept(nodes.getNeighbor(right, downward));
            action.accept(nodes.getNeighbor(left, upward));
            action.accept(nodes.getNeighbor(right, upward));
            action.accept(nodes.getNeighbor(left, downward));
            action.accept(nodes.getNeighbor(front, forward));
            action.accept(nodes.getNeighbor(back, backward));
            action.accept(nodes.getNeighbor(right, rightward));
            action.accept(nodes.getNeighbor(left, leftward));
            action.accept(nodes.getNeighbor(below, downward));
            action.accept(nodes.getNeighbor(above, upward));
        }
    }, 
    HORIZONTAL_FIRST_INWARD(new int[][] { { 0, 2, 1, 3, 4, 5 }, { 1, 3, 2, 0, 4, 5 }, { 2, 0, 3, 1, 4, 5 }, { 3, 1, 0, 2, 4, 5 } }, new int[][] { { 0, 2, 1, 3 }, { 1, 3, 2, 0 }, { 2, 0, 3, 1 }, { 3, 1, 0, 2 } }) {
        @Override
        public void forEachNeighbor(final WireHandler.NodeProvider nodes, final Node source, final int forward, final Consumer<Node> action) {
            final int rightward = forward + 1 & 0x3;
            final int backward = forward + 2 & 0x3;
            final int leftward = forward + 3 & 0x3;
            final int downward = 4;
            final int upward = 5;
            final Node front = nodes.getNeighbor(source, forward);
            final Node right = nodes.getNeighbor(source, rightward);
            final Node back = nodes.getNeighbor(source, backward);
            final Node left = nodes.getNeighbor(source, leftward);
            final Node below = nodes.getNeighbor(source, downward);
            final Node above = nodes.getNeighbor(source, upward);
            action.accept(nodes.getNeighbor(front, forward));
            action.accept(nodes.getNeighbor(back, backward));
            action.accept(nodes.getNeighbor(right, rightward));
            action.accept(nodes.getNeighbor(left, leftward));
            action.accept(nodes.getNeighbor(below, downward));
            action.accept(nodes.getNeighbor(above, upward));
            action.accept(nodes.getNeighbor(front, rightward));
            action.accept(nodes.getNeighbor(back, leftward));
            action.accept(nodes.getNeighbor(front, leftward));
            action.accept(nodes.getNeighbor(back, rightward));
            action.accept(nodes.getNeighbor(front, downward));
            action.accept(nodes.getNeighbor(back, upward));
            action.accept(nodes.getNeighbor(front, upward));
            action.accept(nodes.getNeighbor(back, downward));
            action.accept(nodes.getNeighbor(right, downward));
            action.accept(nodes.getNeighbor(left, upward));
            action.accept(nodes.getNeighbor(right, upward));
            action.accept(nodes.getNeighbor(left, downward));
            action.accept(front);
            action.accept(back);
            action.accept(right);
            action.accept(left);
            action.accept(below);
            action.accept(above);
        }
    }, 
    VERTICAL_FIRST_OUTWARD(new int[][] { { 4, 5, 0, 2, 1, 3 }, { 4, 5, 1, 3, 2, 0 }, { 4, 5, 2, 0, 3, 1 }, { 4, 5, 3, 1, 0, 2 } }, new int[][] { { 0, 2, 1, 3 }, { 1, 3, 2, 0 }, { 2, 0, 3, 1 }, { 3, 1, 0, 2 } }) {
        @Override
        public void forEachNeighbor(final WireHandler.NodeProvider nodes, final Node source, final int forward, final Consumer<Node> action) {
            final int rightward = forward + 1 & 0x3;
            final int backward = forward + 2 & 0x3;
            final int leftward = forward + 3 & 0x3;
            final int downward = 4;
            final int upward = 5;
            final Node front = nodes.getNeighbor(source, forward);
            final Node right = nodes.getNeighbor(source, rightward);
            final Node back = nodes.getNeighbor(source, backward);
            final Node left = nodes.getNeighbor(source, leftward);
            final Node below = nodes.getNeighbor(source, downward);
            final Node above = nodes.getNeighbor(source, upward);
            action.accept(below);
            action.accept(above);
            action.accept(front);
            action.accept(back);
            action.accept(right);
            action.accept(left);
            action.accept(nodes.getNeighbor(below, forward));
            action.accept(nodes.getNeighbor(above, backward));
            action.accept(nodes.getNeighbor(below, backward));
            action.accept(nodes.getNeighbor(above, forward));
            action.accept(nodes.getNeighbor(below, rightward));
            action.accept(nodes.getNeighbor(above, leftward));
            action.accept(nodes.getNeighbor(below, leftward));
            action.accept(nodes.getNeighbor(above, rightward));
            action.accept(nodes.getNeighbor(front, rightward));
            action.accept(nodes.getNeighbor(back, leftward));
            action.accept(nodes.getNeighbor(front, leftward));
            action.accept(nodes.getNeighbor(back, rightward));
            action.accept(nodes.getNeighbor(below, downward));
            action.accept(nodes.getNeighbor(above, upward));
            action.accept(nodes.getNeighbor(front, forward));
            action.accept(nodes.getNeighbor(back, backward));
            action.accept(nodes.getNeighbor(right, rightward));
            action.accept(nodes.getNeighbor(left, leftward));
        }
    }, 
    VERTICAL_FIRST_INWARD(new int[][] { { 4, 5, 0, 2, 1, 3 }, { 4, 5, 1, 3, 2, 0 }, { 4, 5, 2, 0, 3, 1 }, { 4, 5, 3, 1, 0, 2 } }, new int[][] { { 0, 2, 1, 3 }, { 1, 3, 2, 0 }, { 2, 0, 3, 1 }, { 3, 1, 0, 2 } }) {
        @Override
        public void forEachNeighbor(final WireHandler.NodeProvider nodes, final Node source, final int forward, final Consumer<Node> action) {
            final int rightward = forward + 1 & 0x3;
            final int backward = forward + 2 & 0x3;
            final int leftward = forward + 3 & 0x3;
            final int downward = 4;
            final int upward = 5;
            final Node front = nodes.getNeighbor(source, forward);
            final Node right = nodes.getNeighbor(source, rightward);
            final Node back = nodes.getNeighbor(source, backward);
            final Node left = nodes.getNeighbor(source, leftward);
            final Node below = nodes.getNeighbor(source, downward);
            final Node above = nodes.getNeighbor(source, upward);
            action.accept(nodes.getNeighbor(below, downward));
            action.accept(nodes.getNeighbor(above, upward));
            action.accept(nodes.getNeighbor(front, forward));
            action.accept(nodes.getNeighbor(back, backward));
            action.accept(nodes.getNeighbor(right, rightward));
            action.accept(nodes.getNeighbor(left, leftward));
            action.accept(nodes.getNeighbor(below, forward));
            action.accept(nodes.getNeighbor(above, backward));
            action.accept(nodes.getNeighbor(below, backward));
            action.accept(nodes.getNeighbor(above, forward));
            action.accept(nodes.getNeighbor(below, rightward));
            action.accept(nodes.getNeighbor(above, leftward));
            action.accept(nodes.getNeighbor(below, leftward));
            action.accept(nodes.getNeighbor(above, rightward));
            action.accept(nodes.getNeighbor(front, rightward));
            action.accept(nodes.getNeighbor(back, leftward));
            action.accept(nodes.getNeighbor(front, leftward));
            action.accept(nodes.getNeighbor(back, rightward));
            action.accept(below);
            action.accept(above);
            action.accept(front);
            action.accept(back);
            action.accept(right);
            action.accept(left);
        }
    };
    
    private final int[][] directNeighbors;
    private final int[][] cardinalNeighbors;
    private static final /* synthetic */ UpdateOrder[] $VALUES;
    public static final UpdateOrder[] VALUES;
    
    private UpdateOrder(final int[][] directNeighbors, final int[][] cardinalNeighbors) {
        this.directNeighbors = directNeighbors;
        this.cardinalNeighbors = cardinalNeighbors;
    }
    
    public String id() {
        return this.name().toLowerCase(Locale.ENGLISH);
    }
    
    public static UpdateOrder byId(final String id) {
        return valueOf(id.toUpperCase(Locale.ENGLISH));
    }
    
    public int[] directNeighbors(final int forward) {
        return this.directNeighbors[forward];
    }
    
    public int[] cardinalNeighbors(final int forward) {
        return this.cardinalNeighbors[forward];
    }
    
    public abstract void forEachNeighbor(final WireHandler.NodeProvider p0, final Node p1, final int p2, final Consumer<Node> p3);
    
    static {
        $VALUES = $values();
        VALUES = UpdateOrder.$VALUES;
    }
}
