// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval = true)
public class ExactMatchConversationCanceller implements ConversationCanceller
{
    private String escapeSequence;
    
    public ExactMatchConversationCanceller(@NotNull final String escapeSequence) {
        this.escapeSequence = escapeSequence;
    }
    
    @Override
    public void setConversation(@NotNull final Conversation conversation) {
    }
    
    @Override
    public boolean cancelBasedOnInput(@NotNull final ConversationContext context, @NotNull final String input) {
        return input.equals(this.escapeSequence);
    }
    
    @NotNull
    @Override
    public ConversationCanceller clone() {
        return new ExactMatchConversationCanceller(this.escapeSequence);
    }
}
