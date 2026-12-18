// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.minecraft.world.Container;

public interface CraftingContainer extends Container, StackedContentsCompatible
{
    int getWidth();
    
    int getHeight();
    
    List<ItemStack> getItems();
    
    default RecipeHolder<CraftingRecipe> getCurrentRecipe() {
        return null;
    }
    
    default void setCurrentRecipe(final RecipeHolder<CraftingRecipe> recipe) {
    }
    
    default CraftingInput asCraftInput() {
        return this.asPositionedCraftInput().input();
    }
    
    default CraftingInput.Positioned asPositionedCraftInput() {
        return CraftingInput.ofPositioned(this.getWidth(), this.getHeight(), this.getItems());
    }
}
