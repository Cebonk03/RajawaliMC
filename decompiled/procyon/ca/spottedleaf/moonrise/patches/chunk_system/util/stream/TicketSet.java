// 
// Decompiled by Procyon v0.6.0
// 

package ca.spottedleaf.moonrise.patches.chunk_system.util.stream;

import java.util.function.Consumer;
import java.util.NoSuchElementException;
import java.util.Iterator;
import ca.spottedleaf.moonrise.patches.chunk_system.scheduling.ChunkHolderManager;
import java.util.Arrays;
import java.util.Objects;
import net.minecraft.server.level.Ticket;
import java.util.AbstractSet;

public final class TicketSet extends AbstractSet<Ticket>
{
    private Ticket[] tickets;
    private int size;
    
    public TicketSet(final int initialCapacity) {
        this.tickets = new Ticket[initialCapacity];
    }
    
    private TicketSet(final Ticket[] tickets, final int size) {
        this.tickets = tickets;
        this.size = size;
    }
    
    private static int binarySearch(final Ticket[] tickets, int start, int end, final Ticket key) {
        Objects.checkFromToIndex(start, end, tickets.length);
        --end;
        while (start <= end) {
            final int middle = start + end >>> 1;
            final Ticket ticket = tickets[middle];
            final int cmp = ticket.compareTo((Object)key);
            if (cmp < 0) {
                start = middle + 1;
            }
            else {
                if (cmp <= 0) {
                    return middle;
                }
                end = middle - 1;
            }
        }
        return ~start;
    }
    
    private void expand() {
        int newSize = this.tickets.length + (this.tickets.length >> 1);
        if (newSize < 0) {
            newSize = Integer.MAX_VALUE;
            if (newSize == this.tickets.length) {
                throw new IllegalStateException("Cannot service more than Integer.MAX_VALUE elements!");
            }
        }
        newSize = Math.max(4, newSize);
        this.tickets = Arrays.copyOf(this.tickets, newSize);
    }
    
    private void checkCapacity(final int size) {
        if (size <= this.tickets.length) {
            return;
        }
        this.expand();
    }
    
    private void addAt(final int index, final Ticket ticket) {
        this.checkCapacity(this.size + 1);
        if (index != this.size) {
            System.arraycopy(this.tickets, index, this.tickets, index + 1, this.size - index);
        }
        ++this.size;
        this.tickets[index] = ticket;
    }
    
    private void removeAt(final int index) {
        final int size = this.size - 1;
        this.size = size;
        if (index != size) {
            System.arraycopy(this.tickets, index + 1, this.tickets, index, this.size - index);
        }
        this.tickets[this.size] = null;
    }
    
    public TicketSet copy() {
        final int size = this.size;
        return new TicketSet(Arrays.copyOf(this.tickets, size), size);
    }
    
    public Ticket[] copyBackingArray() {
        return this.tickets.clone();
    }
    
    public Ticket replace(final Ticket object) {
        final int index = binarySearch(this.tickets, 0, this.size, object);
        if (index >= 0) {
            final Ticket old = this.tickets[index];
            this.tickets[index] = object;
            return old;
        }
        this.addAt(~index, object);
        return object;
    }
    
    public Ticket removeAndGet(final Ticket object) {
        final int idx = binarySearch(this.tickets, 0, this.size, object);
        if (idx < 0) {
            return null;
        }
        final Ticket ret = this.tickets[idx];
        this.removeAt(idx);
        return ret;
    }
    
    public Ticket first() {
        Objects.checkIndex(0, this.size);
        return this.tickets[0];
    }
    
    public Ticket last() {
        Objects.checkIndex(this.size - 1, this.size);
        return this.tickets[this.size - 1];
    }
    
    @Override
    public int size() {
        return this.size;
    }
    
    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }
    
    @Override
    public boolean add(final Ticket ticket) {
        final int index = binarySearch(this.tickets, 0, this.size, ticket);
        if (index >= 0) {
            return false;
        }
        this.addAt(~index, ticket);
        return true;
    }
    
    @Override
    public boolean remove(final Object value) {
        final int idx = binarySearch(this.tickets, 0, this.size, (Ticket)value);
        if (idx < 0) {
            return false;
        }
        this.removeAt(idx);
        return true;
    }
    
    public int expireAndRemoveInto(final Ticket[] array) {
        Objects.checkFromIndexSize(0, this.size, array.length);
        int removed = 0;
        int i = 0;
        final int len = this.size;
        final Ticket[] tickets = this.tickets;
        while (i < len) {
            final Ticket ticket = tickets[i++];
            if (!ChunkHolderManager.tickTicket(ticket)) {
                continue;
            }
            array[removed++] = ticket;
            int lastIndex = i - 1;
            while (i < len) {
                final Ticket curr = tickets[i];
                if (!ChunkHolderManager.tickTicket(curr)) {
                    tickets[lastIndex++] = curr;
                }
                else {
                    array[removed++] = curr;
                }
                ++i;
            }
            Arrays.fill(tickets, lastIndex, len, null);
            this.size = lastIndex;
            return removed;
        }
        return removed;
    }
    
    @Override
    public Iterator<Ticket> iterator() {
        return new Itr();
    }
    
    private class Itr implements Iterator<Ticket>
    {
        private static final int REMOVED = -1;
        private int index;
        private int lastReturned;
        
        private Itr() {
            this.lastReturned = -1;
        }
        
        @Override
        public boolean hasNext() {
            return this.index < TicketSet.this.size;
        }
        
        @Override
        public Ticket next() {
            if (this.index >= TicketSet.this.size) {
                throw new NoSuchElementException();
            }
            final Ticket[] tickets = TicketSet.this.tickets;
            final int lastReturned = this.index++;
            this.lastReturned = lastReturned;
            return tickets[lastReturned];
        }
        
        @Override
        public void remove() {
            final int lastReturned = this.lastReturned;
            if (lastReturned == -1) {
                throw new IllegalStateException();
            }
            this.lastReturned = -1;
            this.index = lastReturned;
            TicketSet.this.removeAt(lastReturned);
        }
        
        @Override
        public void forEachRemaining(final Consumer<? super Ticket> action) {
            Objects.requireNonNull(action);
            while (this.hasNext()) {
                action.accept(this.next());
            }
        }
    }
}
