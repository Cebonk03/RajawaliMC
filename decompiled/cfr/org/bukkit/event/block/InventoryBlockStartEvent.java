/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.block;

import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class InventoryBlockStartEvent
extends BlockEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    protected ItemStack source;
    private static transient /* synthetic */ String QrNjHaJZwZ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public InventoryBlockStartEvent(@NotNull Block block, @NotNull ItemStack source) {
        super(block);
        this.source = source;
    }

    @NotNull
    public ItemStack getSource() {
        return this.source;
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

