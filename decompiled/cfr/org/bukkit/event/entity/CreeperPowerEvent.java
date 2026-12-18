/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.entity.Creeper;
import org.bukkit.entity.LightningStrike;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CreeperPowerEvent
extends EntityEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final PowerCause cause;
    private LightningStrike bolt;
    private boolean cancelled;
    private static transient /* synthetic */ String WnkLwzDEWH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public CreeperPowerEvent(@NotNull Creeper creeper, @NotNull LightningStrike bolt, @NotNull PowerCause cause) {
        this(creeper, cause);
        this.bolt = bolt;
    }

    @ApiStatus.Internal
    public CreeperPowerEvent(@NotNull Creeper creeper, @NotNull PowerCause cause) {
        super(creeper);
        this.cause = cause;
    }

    @Override
    @NotNull
    public Creeper getEntity() {
        return (Creeper)this.entity;
    }

    @Nullable
    public LightningStrike getLightning() {
        return this.bolt;
    }

    @NotNull
    public PowerCause getCause() {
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

    public static enum PowerCause {
        LIGHTNING,
        SET_ON,
        SET_OFF;

    }
}

