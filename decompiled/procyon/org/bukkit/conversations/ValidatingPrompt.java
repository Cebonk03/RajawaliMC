// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.bukkit.ChatColor;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public abstract class ValidatingPrompt implements Prompt
{
    @Nullable
    @Override
    public Prompt acceptInput(@NotNull final ConversationContext context, @Nullable final String input) {
        if (this.isInputValid(context, input)) {
            return this.acceptValidatedInput(context, input);
        }
        final String failPrompt = this.getFailedValidationText(context, input);
        if (failPrompt != null) {
            context.getForWhom().sendRawMessage(String.valueOf(ChatColor.RED) + failPrompt);
        }
        return this;
    }
    
    @Override
    public boolean blocksForInput(@NotNull final ConversationContext context) {
        return true;
    }
    
    protected abstract boolean isInputValid(@NotNull final ConversationContext p0, @NotNull final String p1);
    
    @Nullable
    protected abstract Prompt acceptValidatedInput(@NotNull final ConversationContext p0, @NotNull final String p1);
    
    @Nullable
    protected String getFailedValidationText(@NotNull final ConversationContext context, @NotNull final String invalidInput) {
        return null;
    }
}
