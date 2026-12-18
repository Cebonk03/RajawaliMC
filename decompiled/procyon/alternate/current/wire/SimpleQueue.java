// 
// Decompiled by Procyon v0.6.0
// 

package alternate.current.wire;

import java.util.Iterator;
import java.util.AbstractQueue;

public class SimpleQueue extends AbstractQueue<WireNode>
{
    private WireNode head;
    private WireNode tail;
    private int size;
    
    SimpleQueue() {
    }
    
    @Override
    public boolean offer(final WireNode node) {
        if (node == null) {
            throw new NullPointerException();
        }
        if (this.tail == null) {
            this.tail = node;
            this.head = node;
        }
        else {
            this.tail.next_wire = node;
            this.tail = node;
        }
        ++this.size;
        return true;
    }
    
    @Override
    public WireNode poll() {
        if (this.head == null) {
            return null;
        }
        final WireNode node = this.head;
        final WireNode next = node.next_wire;
        if (next == null) {
            final WireNode wireNode = null;
            this.tail = wireNode;
            this.head = wireNode;
        }
        else {
            node.next_wire = null;
            this.head = next;
        }
        --this.size;
        return node;
    }
    
    @Override
    public WireNode peek() {
        return this.head;
    }
    
    @Override
    public void clear() {
        WireNode n;
        for (WireNode node = this.head; node != null; node = node.next_wire, n.next_wire = null) {
            n = node;
        }
        this.head = null;
        this.tail = null;
        this.size = 0;
    }
    
    @Override
    public Iterator<WireNode> iterator() {
        return new SimpleIterator();
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    private class SimpleIterator implements Iterator<WireNode>
    {
        private WireNode curr;
        private WireNode next;
        
        private SimpleIterator(final SimpleQueue simpleQueue) {
            this.next = simpleQueue.head;
        }
        
        @Override
        public boolean hasNext() {
            if (this.next == null && this.curr != null) {
                this.next = this.curr.next_wire;
            }
            return this.next != null;
        }
        
        @Override
        public WireNode next() {
            this.curr = this.next;
            this.next = this.curr.next_wire;
            return this.curr;
        }
    }
}
