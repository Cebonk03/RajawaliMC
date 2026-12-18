// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerPickupExperienceEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final ExperienceOrb experienceOrb;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerPickupExperienceEvent(final Player player, final ExperienceOrb experienceOrb) {
        super(player);
        this.experienceOrb = experienceOrb;
    }
    
    public ExperienceOrb getExperienceOrb() {
        return this.experienceOrb;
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
        return PlayerPickupExperienceEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerPickupExperienceEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
