// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view;

import org.bukkit.inventory.Inventory;
import org.bukkit.enchantments.EnchantmentOffer;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.EnchantingInventory;
import org.bukkit.inventory.InventoryView;

public interface EnchantmentView extends InventoryView
{
    @NotNull
    EnchantingInventory getTopInventory();
    
    int getEnchantmentSeed();
    
    void setEnchantmentSeed(final int p0);
    
    EnchantmentOffer[] getOffers();
    
    void setOffers(final EnchantmentOffer[] p0) throws IllegalArgumentException;
}
