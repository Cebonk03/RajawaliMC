// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.weather;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.World;
import org.bukkit.entity.LightningStrike;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class LightningStrikeEvent extends WeatherEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final LightningStrike bolt;
    private final Cause cause;
    private boolean cancelled;
    
    @Deprecated(since = "1.13.1", forRemoval = true)
    @ApiStatus.Internal
    public LightningStrikeEvent(@NotNull final World world, @NotNull final LightningStrike bolt) {
        this(world, bolt, Cause.UNKNOWN);
    }
    
    @ApiStatus.Internal
    public LightningStrikeEvent(@NotNull final World world, @NotNull final LightningStrike bolt, @NotNull final Cause cause) {
        super(world);
        this.bolt = bolt;
        this.cause = cause;
    }
    
    @NotNull
    public LightningStrike getLightning() {
        return this.bolt;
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
        return LightningStrikeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return LightningStrikeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Cause
    {
        COMMAND, 
        CUSTOM, 
        SPAWNER, 
        TRIDENT, 
        TRAP, 
        WEATHER, 
        ENCHANTMENT, 
        UNKNOWN;
    }
}
