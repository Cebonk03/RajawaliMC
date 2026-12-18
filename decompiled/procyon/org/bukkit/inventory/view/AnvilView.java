// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view;

import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.InventoryView;

public interface AnvilView extends InventoryView
{
    @NotNull
    AnvilInventory getTopInventory();
    
    @Nullable
    String getRenameText();
    
    int getRepairItemCountCost();
    
    int getRepairCost();
    
    int getMaximumRepairCost();
    
    void setRepairItemCountCost(final int p0);
    
    void setRepairCost(final int p0);
    
    void setMaximumRepairCost(final int p0);
    
    boolean bypassesEnchantmentLevelRestriction();
    
    void bypassEnchantmentLevelRestriction(final boolean p0);
}
