// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.connection.configuration;

import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.connection.PlayerConfigurationConnection;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Event;

public class AsyncPlayerConnectionConfigureEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final PlayerConfigurationConnection connection;
    
    @ApiStatus.Internal
    public AsyncPlayerConnectionConfigureEvent(final PlayerConfigurationConnection connection) {
        super(true);
        this.connection = connection;
    }
    
    public PlayerConfigurationConnection getConnection() {
        return this.connection;
    }
    
    @Override
    public HandlerList getHandlers() {
        return AsyncPlayerConnectionConfigureEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return AsyncPlayerConnectionConfigureEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
