/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Pose;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class EntityPoseChangeEvent
extends EntityEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Pose pose;
    private static transient /* synthetic */ String KBkhdriwbM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public EntityPoseChangeEvent(@NotNull Entity entity, @NotNull Pose pose) {
        super(entity);
        this.pose = pose;
    }

    @NotNull
    public Pose getPose() {
        return this.pose;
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

