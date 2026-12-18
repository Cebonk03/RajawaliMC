// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerSetSpawnEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Cause cause;
    private Location location;
    private boolean forced;
    private boolean notifyPlayer;
    private Component notification;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerSetSpawnEvent(final Player player, final Cause cause, final Location location, final boolean forced, final boolean notifyPlayer, final Component notification) {
        super(player);
        this.cause = cause;
        this.location = location;
        this.forced = forced;
        this.notifyPlayer = notifyPlayer;
        this.notification = notification;
    }
    
    public Cause getCause() {
        return this.cause;
    }
    
    public Location getLocation() {
        return this.location;
    }
    
    public void setLocation(final Location location) {
        this.location = ((location != null) ? location.clone() : null);
    }
    
    public boolean isForced() {
        return this.forced;
    }
    
    public void setForced(final boolean forced) {
        this.forced = forced;
    }
    
    public boolean willNotifyPlayer() {
        return this.notifyPlayer;
    }
    
    public void setNotifyPlayer(final boolean notifyPlayer) {
        this.notifyPlayer = notifyPlayer;
    }
    
    public Component getNotification() {
        return this.notification;
    }
    
    public void setNotification(final Component notification) {
        this.notification = notification;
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
        return PlayerSetSpawnEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerSetSpawnEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Cause
    {
        BED, 
        RESPAWN_ANCHOR, 
        PLAYER_RESPAWN, 
        COMMAND, 
        PLUGIN, 
        UNKNOWN;
    }
}
