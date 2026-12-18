// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.weather;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class ThunderChangeEvent extends WeatherEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final boolean newThunderState;
    private final Cause cause;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public ThunderChangeEvent(@NotNull final World world, final boolean newThunderState, @NotNull final Cause cause) {
        super(world);
        this.newThunderState = newThunderState;
        this.cause = cause;
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public ThunderChangeEvent(@NotNull final World world, final boolean newThunderState) {
        this(world, newThunderState, Cause.UNKNOWN);
    }
    
    public boolean toThunderState() {
        return this.newThunderState;
    }
    
    @NotNull
    public Cause getCause() {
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
        return ThunderChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return ThunderChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Cause
    {
        COMMAND, 
        NATURAL, 
        SLEEP, 
        PLUGIN, 
        UNKNOWN;
    }
}
