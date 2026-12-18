// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.packet;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class ClientTickEndEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public ClientTickEndEvent(final Player player) {
        super(player);
    }
    
    @Override
    public HandlerList getHandlers() {
        return ClientTickEndEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return ClientTickEndEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
