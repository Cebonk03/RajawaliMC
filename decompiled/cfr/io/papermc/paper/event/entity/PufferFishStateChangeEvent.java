/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.entity;

import org.bukkit.entity.PufferFish;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PufferFishStateChangeEvent
extends EntityEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final int newPuffState;
    private boolean cancelled;
    private static transient /* synthetic */ String VCwWntoiwS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PufferFishStateChangeEvent(PufferFish entity, int newPuffState) {
        super(entity);
        this.newPuffState = newPuffState;
    }

    @Override
    public PufferFish getEntity() {
        return (PufferFish)super.getEntity();
    }

    public int getNewPuffState() {
        return this.newPuffState;
    }

    public boolean isInflating() {
        return this.newPuffState > this.getEntity().getPuffState();
    }

    public boolean isDeflating() {
        return this.newPuffState < this.getEntity().getPuffState();
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

