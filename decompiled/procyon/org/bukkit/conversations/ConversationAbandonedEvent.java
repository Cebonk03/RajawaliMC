// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import java.util.EventObject;

@Deprecated(forRemoval = true)
public class ConversationAbandonedEvent extends EventObject
{
    private ConversationContext context;
    private ConversationCanceller canceller;
    
    public ConversationAbandonedEvent(@NotNull final Conversation conversation) {
        this(conversation, null);
    }
    
    public ConversationAbandonedEvent(@NotNull final Conversation conversation, @Nullable final ConversationCanceller canceller) {
        super(conversation);
        this.context = conversation.getContext();
        this.canceller = canceller;
    }
    
    @Nullable
    public ConversationCanceller getCanceller() {
        return this.canceller;
    }
    
    @NotNull
    public ConversationContext getContext() {
        return this.context;
    }
    
    public boolean gracefulExit() {
        return this.canceller == null;
    }
}
