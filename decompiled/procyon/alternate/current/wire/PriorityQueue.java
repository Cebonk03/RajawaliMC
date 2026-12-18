// 
// Decompiled by Procyon v0.6.0
// 

package alternate.current.wire;

import java.util.Iterator;
import java.util.Arrays;
import java.util.AbstractQueue;

public class PriorityQueue extends AbstractQueue<Node>
{
    private static final int OFFSET = 0;
    private final Node[] tails;
    private Node head;
    private Node tail;
    private int size;
    
    PriorityQueue() {
        this.tails = new Node[16];
    }
    
    @Override
    public boolean offer(final Node node) {
        if (node == null) {
            throw new NullPointerException();
        }
        final int priority = node.priority();
        if (this.contains(node)) {
            if (node.priority == priority) {
                return false;
            }
            this.move(node, priority);
        }
        else {
            this.insert(node, priority);
        }
        return true;
    }
    
    @Override
    public Node poll() {
        if (this.head == null) {
            return null;
        }
        final Node node = this.head;
        final Node next = node.next_node;
        if (next == null) {
            this.clear();
        }
        else {
            if (node.priority != next.priority) {
                this.tails[node.priority + 0] = null;
            }
            node.next_node = null;
            next.prev_node = null;
            this.head = next;
            --this.size;
        }
        return node;
    }
    
    @Override
    public Node peek() {
        return this.head;
    }
    
    @Override
    public void clear() {
        Node n;
        for (Node node = this.head; node != null; node = node.next_node, n.prev_node = null, n.next_node = null) {
            n = node;
        }
        Arrays.fill(this.tails, null);
        this.head = null;
        this.tail = null;
        this.size = 0;
    }
    
    @Override
    public Iterator<Node> iterator() {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    public boolean contains(final Node node) {
        return node == this.head || node.prev_node != null;
    }
    
    private void move(final Node node, final int priority) {
        this.remove(node);
        this.insert(node, priority);
    }
    
    private void remove(final Node node) {
        final Node prev = node.prev_node;
        final Node next = node.next_node;
        if (node == this.tail || node.priority != next.priority) {
            if (node == this.head || node.priority != prev.priority) {
                this.tails[node.priority + 0] = null;
            }
            else {
                this.tails[node.priority + 0] = prev;
            }
        }
        if (node == this.head) {
            this.head = next;
        }
        else {
            prev.next_node = next;
        }
        if (node == this.tail) {
            this.tail = prev;
        }
        else {
            next.prev_node = prev;
        }
        node.prev_node = null;
        node.next_node = null;
        --this.size;
    }
    
    private void insert(final Node node, final int priority) {
        node.priority = priority;
        if (this.head == null) {
            this.tail = node;
            this.head = node;
        }
        else if (priority > this.head.priority) {
            this.linkHead(node);
        }
        else if (priority <= this.tail.priority) {
            this.linkTail(node);
        }
        else {
            this.linkAfter(this.findPrev(node), node);
        }
        this.tails[priority + 0] = node;
        ++this.size;
    }
    
    private void linkHead(final Node node) {
        node.next_node = this.head;
        this.head.prev_node = node;
        this.head = node;
    }
    
    private void linkTail(final Node node) {
        this.tail.next_node = node;
        node.prev_node = this.tail;
        this.tail = node;
    }
    
    private void linkAfter(final Node prev, final Node node) {
        this.linkBetween(prev, node, prev.next_node);
    }
    
    private void linkBetween(final Node prev, final Node node, final Node next) {
        prev.next_node = node;
        node.prev_node = prev;
        node.next_node = next;
        next.prev_node = node;
    }
    
    private Node findPrev(final Node node) {
        Node prev = null;
        for (int i = node.priority + 0; i < this.tails.length; ++i) {
            prev = this.tails[i];
            if (prev != null) {
                break;
            }
        }
        return prev;
    }
}
