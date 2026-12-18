// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.inventory;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import java.util.Collections;
import net.minecraft.world.item.ItemStack;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeHolder;

public interface RecipeCraftingHolder
{
    void setRecipeUsed(final RecipeHolder<?> p0);
    
    RecipeHolder<?> getRecipeUsed();
    
    default void awardUsedRecipes(final Player player, final List<ItemStack> items) {
        final RecipeHolder<?> recipeUsed = this.getRecipeUsed();
        if (recipeUsed != null) {
            player.triggerRecipeCrafted(recipeUsed, items);
            if (!((Recipe)recipeUsed.value()).isSpecial()) {
                player.awardRecipes(Collections.singleton(recipeUsed));
                this.setRecipeUsed(null);
            }
        }
    }
    
    default boolean setRecipeUsed(final ServerPlayer player, final RecipeHolder<?> recipe) {
        if (!((Recipe)recipe.value()).isSpecial() && player.level().getGameRules().get(GameRules.LIMITED_CRAFTING) && !player.getRecipeBook().contains(recipe.id())) {
            return false;
        }
        this.setRecipeUsed(recipe);
        return true;
    }
}
