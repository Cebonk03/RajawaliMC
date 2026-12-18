/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.conversations;

import java.util.UUID;
import org.bukkit.conversations.Conversation;
import org.bukkit.conversations.ConversationAbandonedEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Deprecated(forRemoval=true)
public interface Conversable {
    public boolean isConversing();

    public void acceptConversationInput(@NotNull String var1);

    public boolean beginConversation(@NotNull Conversation var1);

    public void abandonConversation(@NotNull Conversation var1);

    public void abandonConversation(@NotNull Conversation var1, @NotNull ConversationAbandonedEvent var2);

    @ApiStatus.Obsolete
    public void sendRawMessage(@NotNull String var1);

    @Deprecated
    public void sendRawMessage(@Nullable UUID var1, @NotNull String var2);
}

