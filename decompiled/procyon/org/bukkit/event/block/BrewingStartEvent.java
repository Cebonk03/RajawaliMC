// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import com.google.common.base.Preconditions;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Experimental
public class BrewingStartEvent extends InventoryBlockStartEvent
{
    private int brewingTime;
    private int recipeBrewTime;
    
    @ApiStatus.Internal
    public BrewingStartEvent(@NotNull final Block brewingStand, @NotNull final ItemStack source, final int brewingTime) {
        super(brewingStand, source);
        this.recipeBrewTime = 400;
        this.brewingTime = brewingTime;
    }
    
    @Deprecated(since = "1.21", forRemoval = true)
    public int getTotalBrewTime() {
        return this.brewingTime;
    }
    
    @Deprecated(since = "1.21", forRemoval = true)
    public void setTotalBrewTime(final int brewTime) {
        this.setBrewingTime(brewTime);
    }
    
    @ApiStatus.Experimental
    public int getRecipeBrewTime() {
        return this.recipeBrewTime;
    }
    
    @ApiStatus.Experimental
    public void setRecipeBrewTime(final int recipeBrewTime) {
        Preconditions.checkArgument(recipeBrewTime > 0, (Object)"recipeBrewTime must be positive");
        this.recipeBrewTime = recipeBrewTime;
    }
    
    public int getBrewingTime() {
        return this.brewingTime;
    }
    
    public void setBrewingTime(final int brewTime) {
        Preconditions.checkArgument(brewTime >= 0, (Object)"brewTime must be non-negative");
        this.brewingTime = brewTime;
    }
}
