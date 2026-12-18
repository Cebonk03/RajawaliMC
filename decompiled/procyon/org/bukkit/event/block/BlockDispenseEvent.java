// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class BlockDispenseEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private ItemStack item;
    private Vector velocity;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BlockDispenseEvent(@NotNull final Block block, @NotNull final ItemStack item, @NotNull final Vector velocity) {
        super(block);
        this.item = item;
        this.velocity = velocity;
    }
    
    @NotNull
    public ItemStack getItem() {
        return this.item.clone();
    }
    
    public void setItem(@NotNull final ItemStack item) {
        this.item = item;
    }
    
    @NotNull
    public Vector getVelocity() {
        return this.velocity.clone();
    }
    
    public void setVelocity(@NotNull final Vector velocity) {
        this.velocity = velocity.clone();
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
        return BlockDispenseEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockDispenseEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
