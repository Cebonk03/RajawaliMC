/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.threadedregions;

import org.bukkit.event.HandlerList;
import org.bukkit.event.server.ServerEvent;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class RegionizedServerInitEvent
extends ServerEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private static transient /* synthetic */ String sTdYuhauaB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

