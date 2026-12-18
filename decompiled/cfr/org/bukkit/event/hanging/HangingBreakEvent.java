/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.hanging;

import org.bukkit.entity.Hanging;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.hanging.HangingEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class HangingBreakEvent
extends HangingEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final RemoveCause cause;
    private boolean cancelled;
    private static transient /* synthetic */ String NGIOqpHpsA = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public HangingBreakEvent(@NotNull Hanging hanging, @NotNull RemoveCause cause) {
        super(hanging);
        this.cause = cause;
    }

    @NotNull
    public RemoveCause getCause() {
        return this.cause;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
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

    public static enum RemoveCause {
        ENTITY,
        EXPLOSION,
        OBSTRUCTION,
        PHYSICS,
        DEFAULT;

    }
}

