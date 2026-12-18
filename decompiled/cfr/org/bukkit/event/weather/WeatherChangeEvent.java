/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.weather;

import org.bukkit.World;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.weather.WeatherEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class WeatherChangeEvent
extends WeatherEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final boolean newWeatherState;
    private final Cause cause;
    private boolean cancelled;
    private static transient /* synthetic */ String FEdvrVtAoB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public WeatherChangeEvent(@NotNull World world, boolean newWeatherState, @NotNull Cause cause) {
        super(world);
        this.newWeatherState = newWeatherState;
        this.cause = cause;
    }

    @Deprecated(forRemoval=true)
    @ApiStatus.Internal
    public WeatherChangeEvent(@NotNull World world, boolean newWeatherState) {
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
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    public static enum Cause {
        COMMAND,
        NATURAL,
        SLEEP,
        PLUGIN,
        UNKNOWN;

    }
}

