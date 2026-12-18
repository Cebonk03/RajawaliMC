/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.conversations;

import org.bukkit.conversations.ConversationContext;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval=true)
public interface ConversationPrefix {
    @NotNull
    public String getPrefix(@NotNull ConversationContext var1);
}

