// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public abstract class StringPrompt implements Prompt
{
    @Override
    public boolean blocksForInput(@NotNull final ConversationContext context) {
        return true;
    }
}
