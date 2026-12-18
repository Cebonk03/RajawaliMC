// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import java.util.Collections;
import java.util.ArrayList;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import java.util.List;
import org.bukkit.event.HandlerList;

public class BlockPistonExtendEvent extends BlockPistonEvent
{
    private static final HandlerList HANDLER_LIST;
    private final int length;
    private List<Block> blocks;
    
    @Deprecated(since = "1.8", forRemoval = true)
    @ApiStatus.Internal
    public BlockPistonExtendEvent(@NotNull final Block block, final int length, @NotNull final BlockFace direction) {
        super(block, direction);
        this.length = length;
    }
    
    @ApiStatus.Internal
    public BlockPistonExtendEvent(@NotNull final Block block, @NotNull final List<Block> blocks, @NotNull final BlockFace direction) {
        super(block, direction);
        this.length = blocks.size();
        this.blocks = blocks;
    }
    
    @Deprecated(since = "1.8")
    public int getLength() {
        return this.length;
    }
    
    @NotNull
    public List<Block> getBlocks() {
        if (this.blocks == null) {
            final List<Block> tmp = new ArrayList<Block>();
            for (int i = 0; i < this.length; ++i) {
                tmp.add(this.block.getRelative(this.getDirection(), i + 1));
            }
            this.blocks = Collections.unmodifiableList((List<? extends Block>)tmp);
        }
        return this.blocks;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BlockPistonExtendEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockPistonExtendEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
