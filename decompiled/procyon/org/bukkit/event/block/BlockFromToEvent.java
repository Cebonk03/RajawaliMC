// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BlockFromToEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    protected Block to;
    protected BlockFace face;
    protected boolean cancelled;
    
    @ApiStatus.Internal
    public BlockFromToEvent(@NotNull final Block block, @NotNull final BlockFace face) {
        super(block);
        this.face = face;
    }
    
    @ApiStatus.Internal
    public BlockFromToEvent(@NotNull final Block block, @NotNull final Block toBlock) {
        this(block, BlockFace.SELF);
        this.to = toBlock;
    }
    
    @NotNull
    public BlockFace getFace() {
        return this.face;
    }
    
    @NotNull
    public Block getToBlock() {
        if (this.to == null) {
            this.to = this.block.getRelative(this.face);
        }
        return this.to;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BlockFromToEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockFromToEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
