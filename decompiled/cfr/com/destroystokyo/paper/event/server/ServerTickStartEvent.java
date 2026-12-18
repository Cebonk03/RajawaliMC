/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.event.server;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ServerTickStartEvent
extends Event {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final int tickNumber;
    private static transient /* synthetic */ String batwhApNfj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public ServerTickStartEvent(int tickNumber) {
        this.tickNumber = tickNumber;
    }

    public int getTickNumber() {
        return this.tickNumber;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

