// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.weather;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class WeatherChangeEvent extends WeatherEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final boolean newWeatherState;
    private final Cause cause;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public WeatherChangeEvent(@NotNull final World world, final boolean newWeatherState, @NotNull final Cause cause) {
        super(world);
        this.newWeatherState = newWeatherState;
        this.cause = cause;
    }
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public WeatherChangeEvent(@NotNull final World world, final boolean newWeatherState) {
        this(world, newWeatherState, Cause.UNKNOWN);
    }
    
    public boolean toWeatherState() {
        return this.newWeatherState;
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
        return WeatherChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return WeatherChangeEvent.HANDLER_LIST;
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
