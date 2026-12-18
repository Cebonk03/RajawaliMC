// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

public class InventoryMoveItemEvent extends Event implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Inventory sourceInventory;
    private final Inventory destinationInventory;
    private ItemStack itemStack;
    private final boolean didSourceInitiate;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public InventoryMoveItemEvent(@NotNull final Inventory sourceInventory, @NotNull final ItemStack itemStack, @NotNull final Inventory destinationInventory, final boolean didSourceInitiate) {
        Preconditions.checkArgument(itemStack != null, (Object)"ItemStack cannot be null");
        this.sourceInventory = sourceInventory;
        this.itemStack = itemStack;
        this.destinationInventory = destinationInventory;
        this.didSourceInitiate = didSourceInitiate;
    }
    
    @NotNull
    public Inventory getSource() {
        return this.sourceInventory;
    }
    
    @NotNull
    public ItemStack getItem() {
        return this.itemStack;
    }
    
    public void setItem(@NotNull final ItemStack itemStack) {
        Preconditions.checkArgument(itemStack != null, (Object)"ItemStack cannot be null. Cancel the event if you want nothing to be transferred.");
        this.itemStack = itemStack.clone();
    }
    
    @NotNull
    public Inventory getDestination() {
        return this.destinationInventory;
    }
    
    @NotNull
    public Inventory getInitiator() {
        return this.didSourceInitiate ? this.sourceInventory : this.destinationInventory;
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
        return InventoryMoveItemEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return InventoryMoveItemEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
