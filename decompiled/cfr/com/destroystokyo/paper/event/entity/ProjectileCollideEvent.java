/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@Deprecated(since="1.19.3")
public class ProjectileCollideEvent
extends EntityEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    @NotNull
    private final Entity collidedWith;
    private boolean cancelled;
    private static transient /* synthetic */ String gnqdTZEyuE = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public ProjectileCollideEvent(@NotNull Projectile projectile, @NotNull Entity collidedWith) {
        super(projectile);
        this.collidedWith = collidedWith;
    }

    @Override
    @NotNull
    public Projectile getEntity() {
        return (Projectile)super.getEntity();
    }

    @NotNull
    public Entity getCollidedWith() {
        return this.collidedWith;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }
}

