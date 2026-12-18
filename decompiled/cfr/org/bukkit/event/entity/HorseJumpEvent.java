/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.entity.AbstractHorse;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class HorseJumpEvent
extends EntityEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private float power;
    private boolean cancelled;
    private static transient /* synthetic */ String YgQNkjMvpf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public HorseJumpEvent(@NotNull AbstractHorse horse, float power) {
        super(horse);
        this.power = power;
    }

    @Override
    @NotNull
    public AbstractHorse getEntity() {
        return (AbstractHorse)this.entity;
    }

    public float getPower() {
        return this.power;
    }

    @Deprecated(since="1.9")
    public void setPower(float power) {
        this.power = power;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    @Deprecated(since="1.9")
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
}

