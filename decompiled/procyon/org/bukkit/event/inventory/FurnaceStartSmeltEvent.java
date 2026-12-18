// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.inventory.CookingRecipe;
import org.bukkit.event.block.InventoryBlockStartEvent;

public class FurnaceStartSmeltEvent extends InventoryBlockStartEvent
{
    private final CookingRecipe<?> recipe;
    private int totalCookTime;
    
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public FurnaceStartSmeltEvent(@NotNull final Block furnace, @NotNull final ItemStack source, @NotNull final CookingRecipe<?> recipe) {
        this(furnace, source, recipe, recipe.getCookingTime());
    }
    
    @ApiStatus.Internal
    public FurnaceStartSmeltEvent(@NotNull final Block furnace, @NotNull final ItemStack source, @NotNull final CookingRecipe<?> recipe, final int cookingTime) {
        super(furnace, source);
        this.recipe = recipe;
        this.totalCookTime = cookingTime;
    }
    
    @NotNull
    public CookingRecipe<?> getRecipe() {
        return this.recipe;
    }
    
    public int getTotalCookTime() {
        return this.totalCookTime;
    }
    
    public void setTotalCookTime(final int cookTime) {
        this.totalCookTime = cookTime;
    }
}
