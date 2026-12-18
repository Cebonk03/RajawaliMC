// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.BlockState;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;

public class BlockSpreadEvent extends BlockFormEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Block source;
    
    @ApiStatus.Internal
    public BlockSpreadEvent(@NotNull final Block block, @NotNull final Block source, @NotNull final BlockState newState) {
        super(block, newState);
        this.source = source;
    }
    
    @NotNull
    public Block getSource() {
        return this.source;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BlockSpreadEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockSpreadEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
