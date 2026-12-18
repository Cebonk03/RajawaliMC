// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.world;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class TimeSkipEvent extends WorldEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final SkipReason skipReason;
    private long skipAmount;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public TimeSkipEvent(@NotNull final World world, @NotNull final SkipReason skipReason, final long skipAmount) {
        super(world);
        this.skipReason = skipReason;
        this.skipAmount = skipAmount;
    }
    
    @NotNull
    public SkipReason getSkipReason() {
        return this.skipReason;
    }
    
    public long getSkipAmount() {
        return this.skipAmount;
    }
    
    public void setSkipAmount(final long skipAmount) {
        this.skipAmount = skipAmount;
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
        return TimeSkipEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return TimeSkipEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum SkipReason
    {
        COMMAND, 
        CUSTOM, 
        NIGHT_SKIP;
    }
}
