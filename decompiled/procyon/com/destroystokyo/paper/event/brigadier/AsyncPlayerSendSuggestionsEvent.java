// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.brigadier;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import com.mojang.brigadier.suggestion.Suggestions;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class AsyncPlayerSendSuggestionsEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private Suggestions suggestions;
    private final String buffer;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public AsyncPlayerSendSuggestionsEvent(final Player player, final Suggestions suggestions, final String buffer) {
        super(player, !Bukkit.isPrimaryThread());
        this.suggestions = suggestions;
        this.buffer = buffer;
    }
    
    public String getBuffer() {
        return this.buffer;
    }
    
    public Suggestions getSuggestions() {
        return this.suggestions;
    }
    
    public void setSuggestions(final Suggestions suggestions) {
        this.suggestions = suggestions;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return AsyncPlayerSendSuggestionsEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return AsyncPlayerSendSuggestionsEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
