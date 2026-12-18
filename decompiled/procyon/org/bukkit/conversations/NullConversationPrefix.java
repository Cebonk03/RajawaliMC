// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public class NullConversationPrefix implements ConversationPrefix
{
    @NotNull
    @Override
    public String getPrefix(@NotNull final ConversationContext context) {
        return "";
    }
}
