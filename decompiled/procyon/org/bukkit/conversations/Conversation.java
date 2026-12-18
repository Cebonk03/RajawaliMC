// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.conversations;

import java.util.Iterator;
import java.util.ArrayList;
import java.util.Map;
import java.util.HashMap;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.bukkit.plugin.Plugin;
import java.util.List;

@Deprecated(forRemoval = true)
public class Conversation
{
    private Prompt firstPrompt;
    private boolean abandoned;
    protected Prompt currentPrompt;
    protected ConversationContext context;
    protected boolean modal;
    protected boolean localEchoEnabled;
    protected ConversationPrefix prefix;
    protected List<ConversationCanceller> cancellers;
    protected List<ConversationAbandonedListener> abandonedListeners;
    
    public Conversation(@Nullable final Plugin plugin, @NotNull final Conversable forWhom, @Nullable final Prompt firstPrompt) {
        this(plugin, forWhom, firstPrompt, new HashMap<Object, Object>());
    }
    
    public Conversation(@Nullable final Plugin plugin, @NotNull final Conversable forWhom, @Nullable final Prompt firstPrompt, @NotNull final Map<Object, Object> initialSessionData) {
        this.firstPrompt = firstPrompt;
        this.context = new ConversationContext(plugin, forWhom, initialSessionData);
        this.modal = true;
        this.localEchoEnabled = true;
        this.prefix = new NullConversationPrefix();
        this.cancellers = new ArrayList<ConversationCanceller>();
        this.abandonedListeners = new ArrayList<ConversationAbandonedListener>();
    }
    
    @NotNull
    public Conversable getForWhom() {
        return this.context.getForWhom();
    }
    
    public boolean isModal() {
        return this.modal;
    }
    
    void setModal(final boolean modal) {
        this.modal = modal;
    }
    
    public boolean isLocalEchoEnabled() {
        return this.localEchoEnabled;
    }
    
    public void setLocalEchoEnabled(final boolean localEchoEnabled) {
        this.localEchoEnabled = localEchoEnabled;
    }
    
    @NotNull
    public ConversationPrefix getPrefix() {
        return this.prefix;
    }
    
    void setPrefix(@NotNull final ConversationPrefix prefix) {
        this.prefix = prefix;
    }
    
    void addConversationCanceller(@NotNull final ConversationCanceller canceller) {
        canceller.setConversation(this);
        this.cancellers.add(canceller);
    }
    
    @NotNull
    public List<ConversationCanceller> getCancellers() {
        return this.cancellers;
    }
    
    @NotNull
    public ConversationContext getContext() {
        return this.context;
    }
    
    public void begin() {
        if (this.currentPrompt == null) {
            this.abandoned = false;
            this.currentPrompt = this.firstPrompt;
            this.context.getForWhom().beginConversation(this);
        }
    }
    
    @NotNull
    public ConversationState getState() {
        if (this.currentPrompt != null) {
            return ConversationState.STARTED;
        }
        if (this.abandoned) {
            return ConversationState.ABANDONED;
        }
        return ConversationState.UNSTARTED;
    }
    
    public void acceptInput(@NotNull final String input) {
        if (this.currentPrompt != null) {
            if (this.localEchoEnabled) {
                this.context.getForWhom().sendRawMessage(this.prefix.getPrefix(this.context) + input);
            }
            for (final ConversationCanceller canceller : this.cancellers) {
                if (canceller.cancelBasedOnInput(this.context, input)) {
                    this.abandon(new ConversationAbandonedEvent(this, canceller));
                    return;
                }
            }
            this.currentPrompt = this.currentPrompt.acceptInput(this.context, input);
            this.outputNextPrompt();
        }
    }
    
    public synchronized void addConversationAbandonedListener(@NotNull final ConversationAbandonedListener listener) {
        this.abandonedListeners.add(listener);
    }
    
    public synchronized void removeConversationAbandonedListener(@NotNull final ConversationAbandonedListener listener) {
        this.abandonedListeners.remove(listener);
    }
    
    public void abandon() {
        this.abandon(new ConversationAbandonedEvent(this, new ManuallyAbandonedConversationCanceller()));
    }
    
    public synchronized void abandon(@NotNull final ConversationAbandonedEvent details) {
        if (!this.abandoned) {
            this.abandoned = true;
            this.currentPrompt = null;
            this.context.getForWhom().abandonConversation(this);
            for (final ConversationAbandonedListener listener : this.abandonedListeners) {
                listener.conversationAbandoned(details);
            }
        }
    }
    
    public void outputNextPrompt() {
        if (this.currentPrompt == null) {
            this.abandon(new ConversationAbandonedEvent(this));
        }
        else {
            this.context.getForWhom().sendRawMessage(this.prefix.getPrefix(this.context) + this.currentPrompt.getPromptText(this.context));
            if (!this.currentPrompt.blocksForInput(this.context)) {
                this.currentPrompt = this.currentPrompt.acceptInput(this.context, null);
                this.outputNextPrompt();
            }
        }
    }
    
    public enum ConversationState
    {
        UNSTARTED, 
        STARTED, 
        ABANDONED;
    }
}
