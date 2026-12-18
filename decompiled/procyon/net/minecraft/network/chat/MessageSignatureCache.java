// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.network.chat;

import java.util.Set;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import com.google.common.annotations.VisibleForTesting;
import java.util.List;
import java.util.Collection;
import java.util.ArrayDeque;

public class MessageSignatureCache
{
    public static final int NOT_FOUND = -1;
    private static final int DEFAULT_CAPACITY = 128;
    private final MessageSignature[] entries;
    
    public MessageSignatureCache(final int size) {
        this.entries = new MessageSignature[size];
    }
    
    public static MessageSignatureCache createDefault() {
        return new MessageSignatureCache(128);
    }
    
    public int pack(final MessageSignature signature) {
        for (int i = 0; i < this.entries.length; ++i) {
            if (signature.equals(this.entries[i])) {
                return i;
            }
        }
        return -1;
    }
    
    public MessageSignature unpack(final int index) {
        return this.entries[index];
    }
    
    public void push(final SignedMessageBody signedMessageBody, final MessageSignature signature) {
        final List<MessageSignature> list = signedMessageBody.lastSeen().entries();
        final ArrayDeque<MessageSignature> arrayDeque = new ArrayDeque<MessageSignature>(list.size() + 1);
        arrayDeque.addAll(list);
        if (signature != null) {
            arrayDeque.add(signature);
        }
        this.push(arrayDeque);
    }
    
    @VisibleForTesting
    void push(final List<MessageSignature> chatMessages) {
        this.push(new ArrayDeque<MessageSignature>(chatMessages));
    }
    
    private void push(final ArrayDeque<MessageSignature> deque) {
        final Set<MessageSignature> set = new ObjectOpenHashSet<MessageSignature>(deque);
        for (int i = 0; !deque.isEmpty() && i < this.entries.length; ++i) {
            final MessageSignature messageSignature = this.entries[i];
            this.entries[i] = deque.removeLast();
            if (messageSignature != null && !set.contains(messageSignature)) {
                deque.addFirst(messageSignature);
            }
        }
    }
}
