/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.BitSet;
import java.util.Objects;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.chat.LastSeenTrackedEntry;
import net.minecraft.network.chat.MessageSignature;
import org.jspecify.annotations.Nullable;

public class LastSeenMessagesTracker {
    private final @Nullable LastSeenTrackedEntry[] trackedMessages;
    private int tail;
    private int offset;
    private @Nullable MessageSignature lastTrackedMessage;
    private static transient /* synthetic */ String eZeLPTQTAo = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LastSeenMessagesTracker(int size) {
        this.trackedMessages = new LastSeenTrackedEntry[size];
    }

    public boolean addPending(MessageSignature signature, boolean acknowledged) {
        if (Objects.equals(signature, this.lastTrackedMessage)) {
            return false;
        }
        this.lastTrackedMessage = signature;
        this.addEntry(acknowledged ? new LastSeenTrackedEntry(signature, true) : null);
        return true;
    }

    private void addEntry(@Nullable LastSeenTrackedEntry entry) {
        int i = this.tail;
        this.tail = (i + 1) % this.trackedMessages.length;
        ++this.offset;
        this.trackedMessages[i] = entry;
    }

    public void ignorePending(MessageSignature signature) {
        for (int i = 0; i < this.trackedMessages.length; ++i) {
            LastSeenTrackedEntry lastSeenTrackedEntry = this.trackedMessages[i];
            if (lastSeenTrackedEntry == null || !lastSeenTrackedEntry.pending() || !signature.equals(lastSeenTrackedEntry.signature())) continue;
            this.trackedMessages[i] = null;
            break;
        }
    }

    public int getAndClearOffset() {
        int i = this.offset;
        this.offset = 0;
        return i;
    }

    public Update generateAndApplyUpdate() {
        int andClearOffset = this.getAndClearOffset();
        BitSet bitSet = new BitSet(this.trackedMessages.length);
        ObjectArrayList<MessageSignature> list = new ObjectArrayList<MessageSignature>(this.trackedMessages.length);
        for (int i = 0; i < this.trackedMessages.length; ++i) {
            int i1 = (this.tail + i) % this.trackedMessages.length;
            LastSeenTrackedEntry lastSeenTrackedEntry = this.trackedMessages[i1];
            if (lastSeenTrackedEntry == null) continue;
            bitSet.set(i, true);
            list.add(lastSeenTrackedEntry.signature());
            this.trackedMessages[i1] = lastSeenTrackedEntry.acknowledge();
        }
        LastSeenMessages lastSeenMessages = new LastSeenMessages(list);
        LastSeenMessages.Update update = new LastSeenMessages.Update(andClearOffset, bitSet, lastSeenMessages.computeChecksum());
        return new Update(lastSeenMessages, update);
    }

    public int offset() {
        return this.offset;
    }

    public record Update(LastSeenMessages lastSeen, LastSeenMessages.Update update) {
        private static transient /* synthetic */ String EQRjSWbeqS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";
    }
}

