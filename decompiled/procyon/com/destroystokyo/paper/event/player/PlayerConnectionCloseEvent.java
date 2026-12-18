// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import java.net.InetAddress;
import java.util.UUID;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class PlayerConnectionCloseEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final UUID playerUniqueId;
    private final String playerName;
    private final InetAddress ipAddress;
    
    @ApiStatus.Internal
    public PlayerConnectionCloseEvent(final UUID playerUniqueId, final String playerName, final InetAddress ipAddress, final boolean async) {
        super(async);
        this.playerUniqueId = playerUniqueId;
        this.playerName = playerName;
        this.ipAddress = ipAddress;
    }
    
    public UUID getPlayerUniqueId() {
        return this.playerUniqueId;
    }
    
    public String getPlayerName() {
        return this.playerName;
    }
    
    public InetAddress getIpAddress() {
        return this.ipAddress;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerConnectionCloseEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerConnectionCloseEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
