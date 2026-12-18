/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.block;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockPistonEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

public class BlockPistonExtendEvent
extends BlockPistonEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final int length;
    private List<Block> blocks;
    private static transient /* synthetic */ String KRvYmaMxWq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(since="1.8", forRemoval=true)
    @ApiStatus.Internal
    public BlockPistonExtendEvent(@NotNull Block block, int length, @NotNull BlockFace direction) {
        super(block, direction);
        this.length = length;
    }

    @ApiStatus.Internal
    public BlockPistonExtendEvent(@NotNull Block block, @NotNull List<Block> blocks, @NotNull BlockFace direction) {
        super(block, direction);
        this.length = blocks.size();
        this.blocks = blocks;
    }

    @Deprecated(since="1.8")
    public int getLength() {
        return this.length;
    }

    @NotNull
    public @Unmodifiable List<Block> getBlocks() {
        if (this.blocks == null) {
            ArrayList<Block> tmp = new ArrayList<Block>();
            for (int i = 0; i < this.length; ++i) {
                tmp.add(this.block.getRelative(this.getDirection(), i + 1));
            }
            this.blocks = Collections.unmodifiableList(tmp);
        }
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

