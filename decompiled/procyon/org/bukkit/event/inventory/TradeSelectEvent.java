// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.MerchantInventory;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.view.MerchantView;
import org.bukkit.event.HandlerList;

public class TradeSelectEvent extends InventoryInteractEvent
{
    private static final HandlerList HANDLER_LIST;
    private final int index;
    
    @ApiStatus.Internal
    public TradeSelectEvent(@NotNull final MerchantView transaction, final int newIndex) {
        super(transaction);
        this.index = newIndex;
    }
    
    @NotNull
    @Override
    public MerchantInventory getInventory() {
        return (MerchantInventory)super.getInventory();
    }
    
    @NotNull
    public Merchant getMerchant() {
        return this.getInventory().getMerchant();
    }
    
    @NotNull
    @Override
    public MerchantView getView() {
        return (MerchantView)super.getView();
    }
    
    public int getIndex() {
        return this.index;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return TradeSelectEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return TradeSelectEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
