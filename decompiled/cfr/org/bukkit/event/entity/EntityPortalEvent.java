/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.Location;
import org.bukkit.PortalType;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EntityPortalEvent
extends EntityTeleportEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final PortalType type;
    private int searchRadius = 128;
    private boolean canCreatePortal = true;
    private int creationRadius = 16;
    private static transient /* synthetic */ String TNXjslQBfj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public EntityPortalEvent(@NotNull Entity entity, @NotNull Location from, @Nullable Location to) {
        this(entity, from, to, 128);
    }

    @ApiStatus.Internal
    public EntityPortalEvent(@NotNull Entity entity, @NotNull Location from, @Nullable Location to, int searchRadius) {
        super(entity, from, to);
        this.searchRadius = searchRadius;
        this.type = PortalType.CUSTOM;
    }

    @ApiStatus.Internal
    public EntityPortalEvent(@NotNull Entity entity, @NotNull Location from, @Nullable Location to, int searchRadius, boolean canCreatePortal, int creationRadius) {
        this(entity, from, to, searchRadius, canCreatePortal, creationRadius, PortalType.CUSTOM);
    }

    @ApiStatus.Internal
    public EntityPortalEvent(@NotNull Entity entity, @NotNull Location from, @Nullable Location to, int searchRadius, boolean canCreatePortal, int creationRadius, @NotNull PortalType portalType) {
        super(entity, from, to);
        this.type = portalType;
        this.searchRadius = searchRadius;
        this.canCreatePortal = canCreatePortal;
        this.creationRadius = creationRadius;
    }

    @Override
    @Nullable
    public Location getTo() {
        return super.getTo();
    }

    @Override
    public void setTo(@Nullable Location to) {
        super.setTo(to);
    }

    @NotNull
    public PortalType getPortalType() {
        return this.type;
    }

    public void setSearchRadius(int searchRadius) {
        this.searchRadius = searchRadius;
    }

    public int getSearchRadius() {
        return this.searchRadius;
    }

    public boolean getCanCreatePortal() {
        return this.canCreatePortal;
    }

    public void setCanCreatePortal(boolean canCreatePortal) {
        this.canCreatePortal = canCreatePortal;
    }

    public void setCreationRadius(int creationRadius) {
        this.creationRadius = creationRadius;
    }

    public int getCreationRadius() {
        return this.creationRadius;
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

