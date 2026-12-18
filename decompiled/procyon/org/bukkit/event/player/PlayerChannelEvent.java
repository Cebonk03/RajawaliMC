// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public abstract class PlayerChannelEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final String channel;
    
    protected PlayerChannelEvent(@NotNull final Player player, @NotNull final String channel) {
        super(player);
        this.channel = channel;
    }
    
    @NotNull
    public final String getChannel() {
        return this.channel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerChannelEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerChannelEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
