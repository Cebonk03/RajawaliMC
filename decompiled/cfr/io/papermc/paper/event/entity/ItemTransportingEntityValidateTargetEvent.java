/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.entity;

import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.entity.EntityEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class ItemTransportingEntityValidateTargetEvent
extends EntityEvent {
    protected static final HandlerList HANDLER_LIST = new HandlerList();
    private final Block block;
    private boolean allowed = true;
    private static transient /* synthetic */ String KIAhMeGukq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public ItemTransportingEntityValidateTargetEvent(Entity entity, Block block) {
        super(entity);
        this.block = block;
    }

    public void setAllowed(boolean allowed) {
        this.allowed = allowed;
    }

    public boolean isAllowed() {
        return this.allowed;
    }

    public Block getBlock() {
        return this.block;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }
}

