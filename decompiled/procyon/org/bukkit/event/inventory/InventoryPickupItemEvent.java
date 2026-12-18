// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Item;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

public class InventoryPickupItemEvent extends Event implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Inventory inventory;
    private final Item item;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public InventoryPickupItemEvent(@NotNull final Inventory inventory, @NotNull final Item item) {
        this.inventory = inventory;
        this.item = item;
    }
    
    @NotNull
    public Inventory getInventory() {
        return this.inventory;
    }
    
    @NotNull
    public Item getItem() {
        return this.item;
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
        return InventoryPickupItemEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return InventoryPickupItemEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
