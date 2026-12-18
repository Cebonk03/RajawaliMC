/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.network.chat;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.network.chat.MessageSignature;
import net.minecraft.network.chat.SignedMessageBody;
import org.jspecify.annotations.Nullable;

public class MessageSignatureCache {
    public static final int NOT_FOUND = -1;
    private static final int DEFAULT_CAPACITY = 128;
    private final @Nullable MessageSignature[] entries;
    private static transient /* synthetic */ String UmGefivuyX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MessageSignatureCache(int size) {
        this.entries = new MessageSignature[size];
    }

    public static MessageSignatureCache createDefault() {
        return new MessageSignatureCache(128);
    }

    public int pack(MessageSignature signature) {
        for (int i = 0; i < this.entries.length; ++i) {
            if (!signature.equals(this.entries[i])) continue;
            return i;
        }
        return -1;
    }

    public @Nullable MessageSignature unpack(int index) {
        return this.entries[index];
    }

    public void push(SignedMessageBody signedMessageBody, @Nullable MessageSignature signature) {
        List<MessageSignature> list = signedMessageBody.lastSeen().entries();
        ArrayDeque<MessageSignature> arrayDeque = new ArrayDeque<MessageSignature>(list.size() + 1);
        arrayDeque.addAll(list);
        if (signature != null) {
            arrayDeque.add(signature);
        }
        this.push(arrayDeque);
    }

    @VisibleForTesting
    void push(List<MessageSignature> chatMessages) {
        this.push(new ArrayDeque<MessageSignature>(chatMessages));
    }

    private void push(ArrayDeque<MessageSignature> deque) {
        ObjectOpenHashSet<MessageSignature> set = new ObjectOpenHashSet<MessageSignature>(deque);
        for (int i = 0; !deque.isEmpty() && i < this.entries.length; ++i) {
            MessageSignature messageSignature = this.entries[i];
            this.entries[i] = deque.removeLast();
            if (messageSignature == null || set.contains(messageSignature)) continue;
            deque.addFirst(messageSignature);
        }
    }
}

