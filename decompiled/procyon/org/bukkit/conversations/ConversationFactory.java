// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import java.util.Iterator;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import org.jetbrains.annotations.NotNull;
import java.util.List;
import java.util.Map;
import org.bukkit.plugin.Plugin;

@Deprecated(forRemoval = true)
public class ConversationFactory
{
    protected Plugin plugin;
    protected boolean isModal;
    protected boolean localEchoEnabled;
    protected ConversationPrefix prefix;
    protected Prompt firstPrompt;
    protected Map<Object, Object> initialSessionData;
    protected String playerOnlyMessage;
    protected List<ConversationCanceller> cancellers;
    protected List<ConversationAbandonedListener> abandonedListeners;
    
    public ConversationFactory(@NotNull final Plugin plugin) {
        this.plugin = plugin;
        this.isModal = true;
        this.localEchoEnabled = true;
        this.prefix = new NullConversationPrefix();
        this.firstPrompt = Prompt.END_OF_CONVERSATION;
        this.initialSessionData = new HashMap<Object, Object>();
        this.playerOnlyMessage = null;
        this.cancellers = new ArrayList<ConversationCanceller>();
        this.abandonedListeners = new ArrayList<ConversationAbandonedListener>();
    }
    
    @NotNull
    public ConversationFactory withModality(final boolean modal) {
        this.isModal = modal;
        return this;
    }
    
    @NotNull
    public ConversationFactory withLocalEcho(final boolean localEchoEnabled) {
        this.localEchoEnabled = localEchoEnabled;
        return this;
    }
    
    @NotNull
    public ConversationFactory withPrefix(@NotNull final ConversationPrefix prefix) {
        this.prefix = prefix;
        return this;
    }
    
    @NotNull
    public ConversationFactory withTimeout(final int timeoutSeconds) {
        return this.withConversationCanceller(new InactivityConversationCanceller(this.plugin, timeoutSeconds));
    }
    
    @NotNull
    public ConversationFactory withFirstPrompt(@Nullable final Prompt firstPrompt) {
        this.firstPrompt = firstPrompt;
        return this;
    }
    
    @NotNull
    public ConversationFactory withInitialSessionData(@NotNull final Map<Object, Object> initialSessionData) {
        this.initialSessionData = initialSessionData;
        return this;
    }
    
    @NotNull
    public ConversationFactory withEscapeSequence(@NotNull final String escapeSequence) {
        return this.withConversationCanceller(new ExactMatchConversationCanceller(escapeSequence));
    }
    
    @NotNull
    public ConversationFactory withConversationCanceller(@NotNull final ConversationCanceller canceller) {
        this.cancellers.add(canceller);
        return this;
    }
    
    @NotNull
    public ConversationFactory thatExcludesNonPlayersWithMessage(@Nullable final String playerOnlyMessage) {
        this.playerOnlyMessage = playerOnlyMessage;
        return this;
    }
    
    @NotNull
    public ConversationFactory addConversationAbandonedListener(@NotNull final ConversationAbandonedListener listener) {
        this.abandonedListeners.add(listener);
        return this;
    }
    
    @NotNull
    public Conversation buildConversation(@NotNull final Conversable forWhom) {
        if (this.playerOnlyMessage != null && !(forWhom instanceof Player)) {
            return new Conversation(this.plugin, forWhom, new NotPlayerMessagePrompt());
        }
        final Map<Object, Object> copiedInitialSessionData = new HashMap<Object, Object>();
        copiedInitialSessionData.putAll(this.initialSessionData);
        final Conversation conversation = new Conversation(this.plugin, forWhom, this.firstPrompt, copiedInitialSessionData);
        conversation.setModal(this.isModal);
        conversation.setLocalEchoEnabled(this.localEchoEnabled);
        conversation.setPrefix(this.prefix);
        for (final ConversationCanceller canceller : this.cancellers) {
            conversation.addConversationCanceller(canceller.clone());
        }
        for (final ConversationAbandonedListener listener : this.abandonedListeners) {
            conversation.addConversationAbandonedListener(listener);
        }
        return conversation;
    }
    
    private class NotPlayerMessagePrompt extends MessagePrompt
    {
        @NotNull
        @Override
        public String getPromptText(@NotNull final ConversationContext context) {
            return ConversationFactory.this.playerOnlyMessage;
        }
        
        @Nullable
        @Override
        protected Prompt getNextPrompt(@NotNull final ConversationContext context) {
            return Prompt.END_OF_CONVERSATION;
        }
    }
}
