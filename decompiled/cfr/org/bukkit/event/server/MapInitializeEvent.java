/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.server;

import org.bukkit.event.HandlerList;
import org.bukkit.event.server.ServerEvent;
import org.bukkit.map.MapView;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class MapInitializeEvent
extends ServerEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final MapView mapView;
    private static transient /* synthetic */ String wQwKmrkNCk = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public MapInitializeEvent(@NotNull MapView mapView) {
        this.mapView = mapView;
    }

    @NotNull
    public MapView getMap() {
        return this.mapView;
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

