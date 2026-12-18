// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockEvent;

@NullMarked
public class BlockPreDispenseEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack itemStack;
    private final int slot;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BlockPreDispenseEvent(final Block block, final ItemStack itemStack, final int slot) {
        super(block);
        this.itemStack = itemStack;
        this.slot = slot;
    }
    
    public ItemStack getItemStack() {
        return this.itemStack;
    }
    
    public int getSlot() {
        return this.slot;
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
        return BlockPreDispenseEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return BlockPreDispenseEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
