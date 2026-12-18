/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.block;

import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockFormEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class BlockSpreadEvent
extends BlockFormEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Block source;
    private static transient /* synthetic */ String nqrRkoluWS = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public BlockSpreadEvent(@NotNull Block block, @NotNull Block source, @NotNull BlockState newState) {
        super(block, newState);
        this.source = source;
    }

    @NotNull
    public Block getSource() {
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

