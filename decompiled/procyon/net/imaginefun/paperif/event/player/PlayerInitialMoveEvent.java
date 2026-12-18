// 
// Decompiled by Procyon v0.6.0
// 

package net.imaginefun.paperif.event.player;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;

public class PlayerInitialMoveEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    
    public PlayerInitialMoveEvent(final Player player) {
        super(player);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerInitialMoveEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerInitialMoveEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
