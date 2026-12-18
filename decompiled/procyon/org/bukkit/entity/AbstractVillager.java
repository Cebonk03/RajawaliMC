// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.entity;

import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.Merchant;
import org.bukkit.inventory.InventoryHolder;

public interface AbstractVillager extends Breedable, NPC, InventoryHolder, Merchant
{
    @NotNull
    Inventory getInventory();
    
    void resetOffers();
}
