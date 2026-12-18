/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.block;

import java.util.List;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockPistonEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

public class BlockPistonRetractEvent
extends BlockPistonEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final List<Block> blocks;
    private static transient /* synthetic */ String WQtJbSiqMK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public BlockPistonRetractEvent(@NotNull Block block, @NotNull List<Block> blocks, @NotNull BlockFace direction) {
        super(block, direction);
        this.blocks = blocks;
    }

    @Deprecated(since="1.8")
    @NotNull
    public Location getRetractLocation() {
        return this.getBlock().getRelative(this.getDirection(), 2).getLocation();
    }

    @NotNull
    public @Unmodifiable List<Block> getBlocks() {
        return this.blocks;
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

