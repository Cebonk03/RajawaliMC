/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.raid;

import org.bukkit.Raid;
import org.bukkit.World;
import org.bukkit.event.HandlerList;
import org.bukkit.event.raid.RaidEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class RaidStopEvent
extends RaidEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Reason reason;
    private static transient /* synthetic */ String NbUdBhEItB = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public RaidStopEvent(@NotNull Raid raid, @NotNull World world, @NotNull Reason reason) {
        super(raid, world);
        this.reason = reason;
    }

    @NotNull
    public Reason getReason() {
        return this.reason;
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

    public static enum Reason {
        PEACE,
        TIMEOUT,
        FINISHED,
        UNSPAWNABLE,
        NOT_IN_VILLAGE;

    }
}

