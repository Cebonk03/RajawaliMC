/*
 * Decompiled with CFR 0.152.
 */
package gg.hoplite.silvera.event.world;

import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.world.WorldEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class EndPortalTargetWorldEvent
extends WorldEvent {
    private final Entity entity;
    private World targetWorld;
    private static final HandlerList handlers = new HandlerList();
    private static transient /* synthetic */ String mtJvtBbZWX = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public EndPortalTargetWorldEvent(@NotNull World worldContainingPortal, @Nullable World targetWorld, @NotNull Entity entity) {
        super(worldContainingPortal);
        this.entity = entity;
        this.targetWorld = targetWorld;
    }

    public void setTargetWorld(@NotNull World targetWorld) {
        this.targetWorld = targetWorld;
    }

    @Nullable
    public World getTargetWorld() {
        return this.targetWorld;
    }

    @NotNull
    public Entity getEntity() {
        return this.entity;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return handlers;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return handlers;
    }
}

