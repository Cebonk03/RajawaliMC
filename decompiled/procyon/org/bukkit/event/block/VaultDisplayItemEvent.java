// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class VaultDisplayItemEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private ItemStack displayItem;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public VaultDisplayItemEvent(@NotNull final Block vault, @Nullable final ItemStack displayItem) {
        super(vault);
        this.displayItem = displayItem;
    }
    
    @Nullable
    public ItemStack getDisplayItem() {
        return this.displayItem;
    }
    
    public void setDisplayItem(@Nullable final ItemStack displayItem) {
        this.displayItem = displayItem;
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
        return VaultDisplayItemEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return VaultDisplayItemEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
