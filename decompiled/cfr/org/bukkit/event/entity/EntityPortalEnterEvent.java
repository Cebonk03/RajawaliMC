/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.Location;
import org.bukkit.PortalType;
import org.bukkit.entity.Entity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class EntityPortalEnterEvent
extends EntityEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Location location;
    private final PortalType portalType;
    private boolean cancelled;
    private static transient /* synthetic */ String daZlWPNXdv = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(since="1.21")
    @ApiStatus.Internal
    public EntityPortalEnterEvent(@NotNull Entity entity, @NotNull Location location) {
        this(entity, location, PortalType.CUSTOM);
    }

    @ApiStatus.Internal
    public EntityPortalEnterEvent(@NotNull Entity entity, @NotNull Location location, @NotNull PortalType portalType) {
        super(entity);
        this.location = location;
        this.portalType = portalType;
    }

    @NotNull
    public Location getLocation() {
        return this.location.clone();
    }

    public @NotNull PortalType getPortalType() {
        return this.portalType;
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
}

