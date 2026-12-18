// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.inventory.CampfireRecipe;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public class CampfireStartEvent extends InventoryBlockStartEvent
{
    private final CampfireRecipe campfireRecipe;
    private int cookingTime;
    
    @ApiStatus.Internal
    public CampfireStartEvent(@NotNull final Block campfire, @NotNull final ItemStack source, @NotNull final CampfireRecipe recipe) {
        super(campfire, source);
        this.cookingTime = recipe.getCookingTime();
        this.campfireRecipe = recipe;
    }
    
    @NotNull
    public CampfireRecipe getRecipe() {
        return this.campfireRecipe;
    }
    
    public int getTotalCookTime() {
        return this.cookingTime;
    }
    
    public void setTotalCookTime(final int cookTime) {
        this.cookingTime = cookTime;
    }
}
