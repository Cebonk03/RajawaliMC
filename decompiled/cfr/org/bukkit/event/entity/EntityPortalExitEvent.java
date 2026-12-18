/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class EntityPortalExitEvent
extends EntityTeleportEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Vector before;
    private Vector after;
    private static transient /* synthetic */ String HTJHyZvRab = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public EntityPortalExitEvent(@NotNull Entity entity, @NotNull Location from, @NotNull Location to, @NotNull Vector before, @NotNull Vector after) {
        super(entity, from, to);
        this.before = before;
        this.after = after;
    }

    @NotNull
    public Vector getBefore() {
        return this.before.clone();
    }

    @NotNull
    public Vector getAfter() {
        return this.after.clone();
    }

    public void setAfter(@NotNull Vector after) {
        this.after = after.clone();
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

