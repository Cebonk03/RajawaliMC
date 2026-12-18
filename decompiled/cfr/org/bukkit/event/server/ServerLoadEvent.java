/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.server;

import org.bukkit.event.HandlerList;
import org.bukkit.event.server.ServerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class ServerLoadEvent
extends ServerEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final LoadType type;
    private static transient /* synthetic */ String GqrbSevuBm = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public ServerLoadEvent(@NotNull LoadType type) {
        this.type = type;
    }

    @NotNull
    public LoadType getType() {
        return this.type;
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

    public static enum LoadType {
        STARTUP,
        RELOAD;

    }
}

