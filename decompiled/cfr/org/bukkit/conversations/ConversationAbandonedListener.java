/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.conversations;

import java.util.EventListener;
import org.bukkit.conversations.ConversationAbandonedEvent;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval=true)
public interface ConversationAbandonedListener
extends EventListener {
    public void conversationAbandoned(@NotNull ConversationAbandonedEvent var1);
}

