// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Bat;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BatToggleSleepEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final boolean awake;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BatToggleSleepEvent(@NotNull final Bat bat, final boolean awake) {
        super(bat);
        this.awake = awake;
    }
    
    public boolean isAwake() {
        return this.awake;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BatToggleSleepEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BatToggleSleepEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
