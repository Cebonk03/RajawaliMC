// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.bukkit.entity.HumanEntity;
import java.util.List;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.InventoryView;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Event;

public class InventoryEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    protected InventoryView transaction;
    
    @ApiStatus.Internal
    public InventoryEvent(@NotNull final InventoryView transaction) {
        this.transaction = transaction;
    }
    
    @NotNull
    public Inventory getInventory() {
        return this.transaction.getTopInventory();
    }
    
    @NotNull
    public List<HumanEntity> getViewers() {
        return this.transaction.getTopInventory().getViewers();
    }
    
    @NotNull
    public InventoryView getView() {
        return this.transaction;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return InventoryEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return InventoryEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
