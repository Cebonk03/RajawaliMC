// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.NotNull;
import java.util.EventListener;

@Deprecated(forRemoval = true)
public interface ConversationAbandonedListener extends EventListener
{
    void conversationAbandoned(@NotNull final ConversationAbandonedEvent p0);
}
