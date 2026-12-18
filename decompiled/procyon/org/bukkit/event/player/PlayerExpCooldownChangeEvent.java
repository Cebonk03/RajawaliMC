// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class PlayerExpCooldownChangeEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final ChangeReason reason;
    private int newCooldown;
    
    @ApiStatus.Internal
    public PlayerExpCooldownChangeEvent(@NotNull final Player player, final int newCooldown, @NotNull final ChangeReason reason) {
        super(player);
        this.newCooldown = newCooldown;
        this.reason = reason;
    }
    
    @NotNull
    public ChangeReason getReason() {
        return this.reason;
    }
    
    public int getNewCooldown() {
        return this.newCooldown;
    }
    
    public void setNewCooldown(final int newCooldown) {
        this.newCooldown = newCooldown;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerExpCooldownChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerExpCooldownChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum ChangeReason
    {
        PICKUP_ORB, 
        PLUGIN;
    }
}
