// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import java.util.UUID;
import org.bukkit.event.HandlerList;

public class PlayerResourcePackStatusEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final UUID id;
    private final Status status;
    
    @ApiStatus.Internal
    public PlayerResourcePackStatusEvent(@NotNull final Player player, @NotNull final UUID id, @NotNull final Status resourcePackStatus) {
        super(player);
        this.id = id;
        this.status = resourcePackStatus;
    }
    
    @NotNull
    public UUID getID() {
        return this.id;
    }
    
    @NotNull
    public Status getStatus() {
        return this.status;
    }
    
    @Deprecated(forRemoval = true)
    @Contract("-> null")
    public String getHash() {
        return null;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerResourcePackStatusEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerResourcePackStatusEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Status
    {
        SUCCESSFULLY_LOADED, 
        DECLINED, 
        FAILED_DOWNLOAD, 
        ACCEPTED, 
        DOWNLOADED, 
        INVALID_URL, 
        FAILED_RELOAD, 
        DISCARDED;
    }
}
