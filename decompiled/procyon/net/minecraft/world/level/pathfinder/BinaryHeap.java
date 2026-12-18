// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.level.pathfinder;

import java.util.Arrays;

public class BinaryHeap
{
    private Node[] heap;
    private int size;
    
    public BinaryHeap() {
        this.heap = new Node[128];
    }
    
    public Node insert(final Node node) {
        if (node.heapIdx >= 0) {
            throw new IllegalStateException("OW KNOWS!");
        }
        if (this.size == this.heap.length) {
            final Node[] nodes = new Node[this.size << 1];
            System.arraycopy(this.heap, 0, nodes, 0, this.size);
            this.heap = nodes;
        }
        this.heap[this.size] = node;
        node.heapIdx = this.size;
        this.upHeap(this.size++);
        return node;
    }
    
    public void clear() {
        this.size = 0;
    }
    
    public Node peek() {
        return this.heap[0];
    }
    
    public Node pop() {
        final Node node = this.heap[0];
        final Node[] heap = this.heap;
        final int n = 0;
        final Node[] heap2 = this.heap;
        final int size = this.size - 1;
        this.size = size;
        heap[n] = heap2[size];
        this.heap[this.size] = null;
        if (this.size > 0) {
            this.downHeap(0);
        }
        node.heapIdx = -1;
        return node;
    }
    
    public void remove(final Node node) {
        final Node[] heap = this.heap;
        final int heapIdx = node.heapIdx;
        final Node[] heap2 = this.heap;
        final int size = this.size - 1;
        this.size = size;
        heap[heapIdx] = heap2[size];
        this.heap[this.size] = null;
        if (this.size > node.heapIdx) {
            if (this.heap[node.heapIdx].f < node.f) {
                this.upHeap(node.heapIdx);
            }
            else {
                this.downHeap(node.heapIdx);
            }
        }
        node.heapIdx = -1;
    }
    
    public void changeCost(final Node node, final float cost) {
        final float f = node.f;
        node.f = cost;
        if (cost < f) {
            this.upHeap(node.heapIdx);
        }
        else {
            this.downHeap(node.heapIdx);
        }
    }
    
    public int size() {
        return this.size;
    }
    
    private void upHeap(int index) {
        final Node node = this.heap[index];
        final float f = node.f;
        while (index > 0) {
            final int i = index - 1 >> 1;
            final Node node2 = this.heap[i];
            if (f >= node2.f) {
                break;
            }
            this.heap[index] = node2;
            node2.heapIdx = index;
            index = i;
        }
        this.heap[index] = node;
        node.heapIdx = index;
    }
    
    private void downHeap(int index) {
        final Node node = this.heap[index];
        final float f = node.f;
        while (true) {
            final int i = 1 + (index << 1);
            final int i2 = i + 1;
            if (i >= this.size) {
                break;
            }
            final Node node2 = this.heap[i];
            final float f2 = node2.f;
            Node node3;
            float f3;
            if (i2 >= this.size) {
                node3 = null;
                f3 = Float.POSITIVE_INFINITY;
            }
            else {
                node3 = this.heap[i2];
                f3 = node3.f;
            }
            if (f2 < f3) {
                if (f2 >= f) {
                    break;
                }
                this.heap[index] = node2;
                node2.heapIdx = index;
                index = i;
            }
            else {
                if (f3 >= f) {
                    break;
                }
                this.heap[index] = node3;
                node3.heapIdx = index;
                index = i2;
            }
        }
        this.heap[index] = node;
        node.heapIdx = index;
    }
    
    public boolean isEmpty() {
        return this.size == 0;
    }
    
    public Node[] getHeap() {
        return Arrays.copyOf(this.heap, this.size);
    }
}
