// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.Nullable;
import java.util.UUID;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public interface Conversable
{
    boolean isConversing();
    
    void acceptConversationInput(@NotNull final String p0);
    
    boolean beginConversation(@NotNull final Conversation p0);
    
    void abandonConversation(@NotNull final Conversation p0);
    
    void abandonConversation(@NotNull final Conversation p0, @NotNull final ConversationAbandonedEvent p1);
    
    @ApiStatus.Obsolete
    void sendRawMessage(@NotNull final String p0);
    
    @Deprecated
    void sendRawMessage(@Nullable final UUID p0, @NotNull final String p1);
}
