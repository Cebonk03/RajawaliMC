/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.event.server;

import com.destroystokyo.paper.exception.ServerException;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ServerExceptionEvent
extends Event {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final ServerException exception;
    private static transient /* synthetic */ String glgOpIxFbl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public ServerExceptionEvent(ServerException exception) {
        super(!Bukkit.isPrimaryThread());
        this.exception = exception;
    }

    public ServerException getException() {
        return this.exception;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

