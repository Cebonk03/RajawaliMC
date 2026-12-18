// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.Merchant;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.MerchantInventory;
import org.bukkit.inventory.InventoryView;

public interface MerchantView extends InventoryView
{
    @NotNull
    MerchantInventory getTopInventory();
    
    @NotNull
    Merchant getMerchant();
}
