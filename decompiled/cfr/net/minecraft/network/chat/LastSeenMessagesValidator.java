/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.network.chat.LastSeenMessages;
import net.minecraft.network.chat.LastSeenTrackedEntry;
import net.minecraft.network.chat.MessageSignature;
import org.jspecify.annotations.Nullable;

public class LastSeenMessagesValidator {
    private final int lastSeenCount;
    private final ObjectList<LastSeenTrackedEntry> trackedMessages = new ObjectArrayList<LastSeenTrackedEntry>();
    private @Nullable MessageSignature lastPendingMessage;
    private static transient /* synthetic */ String ShnUoYgijy = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public LastSeenMessagesValidator(int lastSeenCount) {
        this.lastSeenCount = lastSeenCount;
        for (int i = 0; i < lastSeenCount; ++i) {
            this.trackedMessages.add(null);
        }
    }

    public void addPending(MessageSignature signature) {
        if (!signature.equals(this.lastPendingMessage)) {
            this.trackedMessages.add(new LastSeenTrackedEntry(signature, true));
            this.lastPendingMessage = signature;
        }
    }

    public int trackedMessagesCount() {
        return this.trackedMessages.size();
    }

    public void applyOffset(int offset) throws ValidationException {
        int i = this.trackedMessages.size() - this.lastSeenCount;
        if (offset < 0 || offset > i) {
            throw new ValidationException("Advanced last seen window by " + offset + " messages, but expected at most " + i);
        }
        this.trackedMessages.removeElements(0, offset);
    }

    public LastSeenMessages applyUpdate(LastSeenMessages.Update update) throws ValidationException {
        this.applyOffset(update.offset());
        ObjectArrayList<MessageSignature> list = new ObjectArrayList<MessageSignature>(update.acknowledged().cardinality());
        if (update.acknowledged().length() > this.lastSeenCount) {
            throw new ValidationException("Last seen update contained " + update.acknowledged().length() + " messages, but maximum window size is " + this.lastSeenCount);
        }
        for (int i = 0; i < this.lastSeenCount; ++i) {
            boolean flag = update.acknowledged().get(i);
            LastSeenTrackedEntry lastSeenTrackedEntry = (LastSeenTrackedEntry)this.trackedMessages.get(i);
            if (flag) {
                if (lastSeenTrackedEntry == null) {
                    throw new ValidationException("Last seen update acknowledged unknown or previously ignored message at index " + i);
                }
                this.trackedMessages.set(i, lastSeenTrackedEntry.acknowledge());
                list.add(lastSeenTrackedEntry.signature());
                continue;
            }
            if (lastSeenTrackedEntry != null && !lastSeenTrackedEntry.pending()) {
                throw new ValidationException("Last seen update ignored previously acknowledged message at index " + i + " and signature " + String.valueOf(lastSeenTrackedEntry.signature()));
            }
            this.trackedMessages.set(i, null);
        }
        LastSeenMessages lastSeenMessages = new LastSeenMessages(list);
        if (!update.verifyChecksum(lastSeenMessages)) {
            throw new ValidationException("Checksum mismatch on last seen update: the client and server must have desynced");
        }
        return lastSeenMessages;
    }

    public static class ValidationException
    extends Exception {
        private static transient /* synthetic */ String cueasoJiCQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        public ValidationException(String message) {
            super(message);
        }
    }
}

