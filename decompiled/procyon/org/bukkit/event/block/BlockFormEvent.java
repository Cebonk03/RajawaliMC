// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.BlockState;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;

public class BlockFormEvent extends BlockGrowEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public BlockFormEvent(@NotNull final Block block, @NotNull final BlockState newState) {
        super(block, newState);
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BlockFormEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockFormEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
