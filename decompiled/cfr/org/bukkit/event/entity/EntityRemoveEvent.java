/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class EntityRemoveEvent
extends EntityEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Cause cause;
    private static transient /* synthetic */ String kLsFnCPPOB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public EntityRemoveEvent(@NotNull Entity entity, @NotNull Cause cause) {
        super(entity);
        this.cause = cause;
    }

    @NotNull
    public Cause getCause() {
        return this.cause;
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
        DEATH,
        DESPAWN,
        DROP,
        ENTER_BLOCK,
        EXPLODE,
        HIT,
        MERGE,
        OUT_OF_WORLD,
        PICKUP,
        PLAYER_QUIT,
        PLUGIN,
        TRANSFORMATION,
        UNLOAD,
        DISCARD;

    }
}

