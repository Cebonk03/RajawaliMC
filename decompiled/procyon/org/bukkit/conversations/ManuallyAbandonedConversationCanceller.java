// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public class ManuallyAbandonedConversationCanceller implements ConversationCanceller
{
    @Override
    public void setConversation(@NotNull final Conversation conversation) {
        throw new UnsupportedOperationException();
    }
    
    @Override
    public boolean cancelBasedOnInput(@NotNull final ConversationContext context, @NotNull final String input) {
        throw new UnsupportedOperationException();
    }
    
    @NotNull
    @Override
    public ConversationCanceller clone() {
        throw new UnsupportedOperationException();
    }
}
