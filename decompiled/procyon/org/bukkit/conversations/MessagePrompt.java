// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public abstract class MessagePrompt implements Prompt
{
    @Override
    public boolean blocksForInput(@NotNull final ConversationContext context) {
        return false;
    }
    
    @Nullable
    @Override
    public Prompt acceptInput(@NotNull final ConversationContext context, @Nullable final String input) {
        return this.getNextPrompt(context);
    }
    
    @Nullable
    protected abstract Prompt getNextPrompt(@NotNull final ConversationContext p0);
}
