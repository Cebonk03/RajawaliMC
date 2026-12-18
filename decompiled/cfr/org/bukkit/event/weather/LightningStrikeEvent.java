/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.weather;

import org.bukkit.World;
import org.bukkit.entity.LightningStrike;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.weather.WeatherEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class LightningStrikeEvent
extends WeatherEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final LightningStrike bolt;
    private final Cause cause;
    private boolean cancelled;
    private static transient /* synthetic */ String GgwdmUNjyD = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(since="1.13.1", forRemoval=true)
    @ApiStatus.Internal
    public LightningStrikeEvent(@NotNull World world, @NotNull LightningStrike bolt) {
        this(world, bolt, Cause.UNKNOWN);
    }

    @ApiStatus.Internal
    public LightningStrikeEvent(@NotNull World world, @NotNull LightningStrike bolt, @NotNull Cause cause) {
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
        CUSTOM,
        SPAWNER,
        TRIDENT,
        TRAP,
        WEATHER,
        ENCHANTMENT,
        UNKNOWN;

    }
}

