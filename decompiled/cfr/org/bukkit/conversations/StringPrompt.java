/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.conversations;

import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.Prompt;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval=true)
public abstract class StringPrompt
implements Prompt {
    @Override
    public boolean blocksForInput(@NotNull ConversationContext context) {
        return true;
    }
}

