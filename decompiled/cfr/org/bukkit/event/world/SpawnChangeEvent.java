/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.world;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.event.HandlerList;
import org.bukkit.event.world.WorldEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class SpawnChangeEvent
extends WorldEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Location previousLocation;
    private static transient /* synthetic */ String kriNsOAGJB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public SpawnChangeEvent(@NotNull World world, @NotNull Location previousLocation) {
        super(world);
        this.previousLocation = previousLocation;
    }

    @NotNull
    public Location getPreviousLocation() {
        return this.previousLocation.clone();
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

