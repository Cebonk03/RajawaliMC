// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.NotNull;
import io.papermc.paper.connection.PlayerConfigurationConnection;
import io.papermc.paper.connection.PlayerCommonConnection;
import org.bukkit.ServerLinks;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.event.Event;

@ApiStatus.Experimental
public class PlayerLinksSendEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final ServerLinks links;
    private final PlayerCommonConnection connection;
    
    @ApiStatus.Internal
    public PlayerLinksSendEvent(@NotNull final PlayerConfigurationConnection connection, @NotNull final ServerLinks links) {
        this.connection = connection;
        this.links = links;
    }
    
    @NotNull
    public PlayerCommonConnection getConnection() {
        return this.connection;
    }
    
    @NotNull
    public ServerLinks getLinks() {
        return this.links;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerLinksSendEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerLinksSendEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
