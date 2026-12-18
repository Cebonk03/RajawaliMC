/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.block;

import org.bukkit.block.Block;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class BlockDispenseEvent
extends BlockEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private ItemStack item;
    private Vector velocity;
    private boolean cancelled;
    private static transient /* synthetic */ String iyoBWegvyj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public BlockDispenseEvent(@NotNull Block block, @NotNull ItemStack item, @NotNull Vector velocity) {
        super(block);
        this.item = item;
        this.velocity = velocity;
    }

    @NotNull
    public ItemStack getItem() {
        return this.item.clone();
    }

    public void setItem(@NotNull ItemStack item) {
        this.item = item;
    }

    @NotNull
    public Vector getVelocity() {
        return this.velocity.clone();
    }

    public void setVelocity(@NotNull Vector velocity) {
        this.velocity = velocity.clone();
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
}

