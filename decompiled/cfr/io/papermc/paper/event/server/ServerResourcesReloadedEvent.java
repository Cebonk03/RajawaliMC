/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.server;

import org.bukkit.event.HandlerList;
import org.bukkit.event.server.ServerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ServerResourcesReloadedEvent
extends ServerEvent {
    public static final HandlerList HANDLER_LIST = new HandlerList();
    private final Cause cause;
    private static transient /* synthetic */ String WljsrxctqU = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public ServerResourcesReloadedEvent(Cause cause) {
        this.cause = cause;
    }

    public Cause getCause() {
        return this.cause;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static enum Cause {
        COMMAND,
        PLUGIN;

    }
}

