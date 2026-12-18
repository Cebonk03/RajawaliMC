// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public interface Prompt extends Cloneable
{
    public static final Prompt END_OF_CONVERSATION = null;
    
    @NotNull
    String getPromptText(@NotNull final ConversationContext p0);
    
    boolean blocksForInput(@NotNull final ConversationContext p0);
    
    @Nullable
    Prompt acceptInput(@NotNull final ConversationContext p0, @Nullable final String p1);
}
