// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view;

import org.bukkit.inventory.Inventory;
import org.bukkit.block.banner.PatternType;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.LoomInventory;
import org.bukkit.inventory.InventoryView;

public interface LoomView extends InventoryView
{
    @NotNull
    LoomInventory getTopInventory();
    
    @NotNull
    List<PatternType> getSelectablePatterns();
    
    int getSelectedPatternIndex();
}
