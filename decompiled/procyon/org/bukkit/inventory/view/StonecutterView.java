// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory.view;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.StonecuttingRecipe;
import java.util.List;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.StonecutterInventory;
import org.bukkit.inventory.InventoryView;

public interface StonecutterView extends InventoryView
{
    @NotNull
    StonecutterInventory getTopInventory();
    
    int getSelectedRecipeIndex();
    
    @NotNull
    List<StonecuttingRecipe> getRecipes();
    
    int getRecipeAmount();
}
