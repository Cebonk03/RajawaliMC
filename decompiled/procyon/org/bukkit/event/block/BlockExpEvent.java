// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;

public class BlockExpEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    private int exp;
    
    @ApiStatus.Internal
    public BlockExpEvent(@NotNull final Block block, final int exp) {
        super(block);
        this.exp = exp;
    }
    
    public int getExpToDrop() {
        return this.exp;
    }
    
    public void setExpToDrop(final int exp) {
        this.exp = exp;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BlockExpEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockExpEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
