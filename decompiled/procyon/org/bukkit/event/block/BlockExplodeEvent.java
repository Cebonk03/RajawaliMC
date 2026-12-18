// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.ExplosionResult;
import org.bukkit.block.Block;
import java.util.List;
import org.bukkit.block.BlockState;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BlockExplodeEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final BlockState blockState;
    private final List<Block> blocks;
    private float yield;
    private final ExplosionResult result;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BlockExplodeEvent(@NotNull final Block block, @NotNull final BlockState blockState, @NotNull final List<Block> blocks, final float yield, @NotNull final ExplosionResult result) {
        super(block);
        this.blockState = blockState;
        this.blocks = blocks;
        this.yield = yield;
        this.result = result;
    }
    
    @NotNull
    public ExplosionResult getExplosionResult() {
        return this.result;
    }
    
    @NotNull
    public BlockState getExplodedBlockState() {
        return this.blockState;
    }
    
    @NotNull
    public List<Block> blockList() {
        return this.blocks;
    }
    
    public float getYield() {
        return this.yield;
    }
    
    public void setYield(final float yield) {
        this.yield = yield;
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
        return BlockExplodeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockExplodeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
