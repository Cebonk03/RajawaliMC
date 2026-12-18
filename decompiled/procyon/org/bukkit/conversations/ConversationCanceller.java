// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public interface ConversationCanceller extends Cloneable
{
    void setConversation(@NotNull final Conversation p0);
    
    boolean cancelBasedOnInput(@NotNull final ConversationContext p0, @NotNull final String p1);
    
    @NotNull
    ConversationCanceller clone();
}
