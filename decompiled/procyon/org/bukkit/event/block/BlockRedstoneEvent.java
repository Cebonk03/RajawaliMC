// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;

public class BlockRedstoneEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    private final int oldCurrent;
    private int newCurrent;
    
    @ApiStatus.Internal
    public BlockRedstoneEvent(@NotNull final Block block, final int oldCurrent, final int newCurrent) {
        super(block);
        this.oldCurrent = oldCurrent;
        this.newCurrent = newCurrent;
    }
    
    public int getOldCurrent() {
        return this.oldCurrent;
    }
    
    public int getNewCurrent() {
        return this.newCurrent;
    }
    
    public void setNewCurrent(final int newCurrent) {
        this.newCurrent = newCurrent;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BlockRedstoneEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockRedstoneEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
