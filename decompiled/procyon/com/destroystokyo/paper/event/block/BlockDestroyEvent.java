// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockExpEvent;

@NullMarked
public class BlockDestroyEvent extends BlockExpEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final BlockData newState;
    private boolean willDrop;
    private boolean playEffect;
    private BlockData effectBlock;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BlockDestroyEvent(final Block block, final BlockData newState, final BlockData effectBlock, final int xp, final boolean willDrop) {
        super(block, xp);
        this.playEffect = true;
        this.newState = newState;
        this.effectBlock = effectBlock;
        this.willDrop = willDrop;
    }
    
    public BlockData getEffectBlock() {
        return this.effectBlock;
    }
    
    public void setEffectBlock(final BlockData effectBlock) {
        this.effectBlock = effectBlock.clone();
    }
    
    public BlockData getNewState() {
        return this.newState.clone();
    }
    
    public boolean willDrop() {
        return this.willDrop;
    }
    
    public void setWillDrop(final boolean willDrop) {
        this.willDrop = willDrop;
    }
    
    public boolean playEffect() {
        return this.playEffect;
    }
    
    public void setPlayEffect(final boolean playEffect) {
        this.playEffect = playEffect;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return BlockDestroyEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return BlockDestroyEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
