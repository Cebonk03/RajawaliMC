// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import it.unimi.dsi.fastutil.objects.ObjectList;
import java.util.List;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.BitSet;
import java.util.Objects;

public class LastSeenMessagesTracker
{
    private final LastSeenTrackedEntry[] trackedMessages;
    private int tail;
    private int offset;
    private MessageSignature lastTrackedMessage;
    
    public LastSeenMessagesTracker(final int size) {
        this.trackedMessages = new LastSeenTrackedEntry[size];
    }
    
    public boolean addPending(final MessageSignature signature, final boolean acknowledged) {
        if (Objects.equals(signature, this.lastTrackedMessage)) {
            return false;
        }
        this.lastTrackedMessage = signature;
        this.addEntry(acknowledged ? new LastSeenTrackedEntry(signature, true) : null);
        return true;
    }
    
    private void addEntry(final LastSeenTrackedEntry entry) {
        final int i = this.tail;
        this.tail = (i + 1) % this.trackedMessages.length;
        ++this.offset;
        this.trackedMessages[i] = entry;
    }
    
    public void ignorePending(final MessageSignature signature) {
        for (int i = 0; i < this.trackedMessages.length; ++i) {
            final LastSeenTrackedEntry lastSeenTrackedEntry = this.trackedMessages[i];
            if (lastSeenTrackedEntry != null && lastSeenTrackedEntry.pending() && signature.equals(lastSeenTrackedEntry.signature())) {
                this.trackedMessages[i] = null;
                break;
            }
        }
    }
    
    public int getAndClearOffset() {
        final int i = this.offset;
        this.offset = 0;
        return i;
    }
    
    public Update generateAndApplyUpdate() {
        final int andClearOffset = this.getAndClearOffset();
        final BitSet bitSet = new BitSet(this.trackedMessages.length);
        final ObjectList<MessageSignature> list = new ObjectArrayList<MessageSignature>(this.trackedMessages.length);
        for (int i = 0; i < this.trackedMessages.length; ++i) {
            final int i2 = (this.tail + i) % this.trackedMessages.length;
            final LastSeenTrackedEntry lastSeenTrackedEntry = this.trackedMessages[i2];
            if (lastSeenTrackedEntry != null) {
                bitSet.set(i, true);
                list.add(lastSeenTrackedEntry.signature());
                this.trackedMessages[i2] = lastSeenTrackedEntry.acknowledge();
            }
        }
        final LastSeenMessages lastSeenMessages = new LastSeenMessages(list);
        final LastSeenMessages.Update update = new LastSeenMessages.Update(andClearOffset, bitSet, lastSeenMessages.computeChecksum());
        return new Update(lastSeenMessages, update);
    }
    
    public int offset() {
        return this.offset;
    }
    
    record Update(LastSeenMessages lastSeen, LastSeenMessages.Update update) {}
}
