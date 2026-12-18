// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerClientLoadedWorldEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final boolean timeout;
    
    @ApiStatus.Internal
    public PlayerClientLoadedWorldEvent(final Player player, final boolean timeout) {
        super(player);
        this.timeout = timeout;
    }
    
    public boolean isTimeout() {
        return this.timeout;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerClientLoadedWorldEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerClientLoadedWorldEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
