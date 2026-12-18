// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.CookingRecipe;
import java.util.Map;

public interface Furnace extends Container
{
    short getBurnTime();
    
    void setBurnTime(final short p0);
    
    short getCookTime();
    
    void setCookTime(final short p0);
    
    int getCookTimeTotal();
    
    void setCookTimeTotal(final int p0);
    
    @NotNull
    Map<CookingRecipe<?>, Integer> getRecipesUsed();
    
    double getCookSpeedMultiplier();
    
    void setCookSpeedMultiplier(final double p0);
    
    int getRecipeUsedCount(@NotNull final NamespacedKey p0);
    
    boolean hasRecipeUsedCount(@NotNull final NamespacedKey p0);
    
    void setRecipeUsedCount(@NotNull final CookingRecipe<?> p0, final int p1);
    
    void setRecipesUsed(@NotNull final Map<CookingRecipe<?>, Integer> p0);
    
    @NotNull
    FurnaceInventory getInventory();
    
    @NotNull
    FurnaceInventory getSnapshotInventory();
}
