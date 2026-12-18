// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.server;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.ApiStatus;
import com.destroystokyo.paper.profile.PlayerProfile;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

@NullMarked
public class WhitelistStateUpdateEvent extends Event implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final PlayerProfile playerProfile;
    private final WhitelistStatus status;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public WhitelistStateUpdateEvent(final PlayerProfile playerProfile, final WhitelistStatus status) {
        this.playerProfile = playerProfile;
        this.status = status;
    }
    
    public OfflinePlayer getPlayer() {
        return Bukkit.getOfflinePlayer(this.playerProfile.getId());
    }
    
    public PlayerProfile getPlayerProfile() {
        return this.playerProfile;
    }
    
    public WhitelistStatus getStatus() {
        return this.status;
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
        return WhitelistStateUpdateEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return WhitelistStateUpdateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum WhitelistStatus
    {
        ADDED, 
        REMOVED;
    }
}
