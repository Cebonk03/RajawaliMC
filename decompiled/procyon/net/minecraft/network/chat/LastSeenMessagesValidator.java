// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.List;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;

public class LastSeenMessagesValidator
{
    private final int lastSeenCount;
    private final ObjectList<LastSeenTrackedEntry> trackedMessages;
    private MessageSignature lastPendingMessage;
    
    public LastSeenMessagesValidator(final int lastSeenCount) {
        this.trackedMessages = new ObjectArrayList<LastSeenTrackedEntry>();
        this.lastSeenCount = lastSeenCount;
        for (int i = 0; i < lastSeenCount; ++i) {
            this.trackedMessages.add(null);
        }
    }
    
    public void addPending(final MessageSignature signature) {
        if (!signature.equals(this.lastPendingMessage)) {
            this.trackedMessages.add(new LastSeenTrackedEntry(signature, true));
            this.lastPendingMessage = signature;
        }
    }
    
    public int trackedMessagesCount() {
        return this.trackedMessages.size();
    }
    
    public void applyOffset(final int offset) throws ValidationException {
        final int i = this.trackedMessages.size() - this.lastSeenCount;
        if (offset >= 0 && offset <= i) {
            this.trackedMessages.removeElements(0, offset);
            return;
        }
        throw new ValidationException("Advanced last seen window by " + offset + " messages, but expected at most " + i);
    }
    
    public LastSeenMessages applyUpdate(final LastSeenMessages.Update update) throws ValidationException {
        this.applyOffset(update.offset());
        final ObjectList<MessageSignature> list = new ObjectArrayList<MessageSignature>(update.acknowledged().cardinality());
        if (update.acknowledged().length() > this.lastSeenCount) {
            throw new ValidationException("Last seen update contained " + update.acknowledged().length() + " messages, but maximum window size is " + this.lastSeenCount);
        }
        for (int i = 0; i < this.lastSeenCount; ++i) {
            final boolean flag = update.acknowledged().get(i);
            final LastSeenTrackedEntry lastSeenTrackedEntry = this.trackedMessages.get(i);
            if (flag) {
                if (lastSeenTrackedEntry == null) {
                    throw new ValidationException("Last seen update acknowledged unknown or previously ignored message at index " + i);
                }
                this.trackedMessages.set(i, lastSeenTrackedEntry.acknowledge());
                list.add(lastSeenTrackedEntry.signature());
            }
            else {
                if (lastSeenTrackedEntry != null && !lastSeenTrackedEntry.pending()) {
                    throw new ValidationException("Last seen update ignored previously acknowledged message at index " + i + " and signature " + String.valueOf(lastSeenTrackedEntry.signature()));
                }
                this.trackedMessages.set(i, null);
            }
        }
        final LastSeenMessages lastSeenMessages = new LastSeenMessages(list);
        if (!update.verifyChecksum(lastSeenMessages)) {
            throw new ValidationException("Checksum mismatch on last seen update: the client and server must have desynced");
        }
        return lastSeenMessages;
    }
    
    public static class ValidationException extends Exception
    {
        public ValidationException(final String message) {
            super(message);
        }
    }
}
