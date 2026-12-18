// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.hanging;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Hanging;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class HangingBreakEvent extends HangingEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final RemoveCause cause;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public HangingBreakEvent(@NotNull final Hanging hanging, @NotNull final RemoveCause cause) {
        super(hanging);
        this.cause = cause;
    }
    
    @NotNull
    public RemoveCause getCause() {
        return this.cause;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HangingBreakEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return HangingBreakEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum RemoveCause
    {
        ENTITY, 
        EXPLOSION, 
        OBSTRUCTION, 
        PHYSICS, 
        DEFAULT;
    }
}
