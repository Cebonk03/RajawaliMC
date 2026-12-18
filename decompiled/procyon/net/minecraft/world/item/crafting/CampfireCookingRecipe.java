// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import org.bukkit.craftbukkit.inventory.CraftCampfireRecipe;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.NamespacedKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CampfireCookingRecipe extends AbstractCookingRecipe
{
    public CampfireCookingRecipe(final String group, final CookingBookCategory category, final Ingredient ingredient, final ItemStack result, final float experience, final int cookingTime) {
        super(group, category, ingredient, result, experience, cookingTime);
    }
    
    @Override
    protected Item furnaceIcon() {
        return Items.CAMPFIRE;
    }
    
    @Override
    public RecipeSerializer<CampfireCookingRecipe> getSerializer() {
        return RecipeSerializer.CAMPFIRE_COOKING_RECIPE;
    }
    
    @Override
    public RecipeType<CampfireCookingRecipe> getType() {
        return RecipeType.CAMPFIRE_COOKING;
    }
    
    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CAMPFIRE;
    }
    
    @Override
    public org.bukkit.inventory.Recipe toBukkitRecipe(final NamespacedKey id) {
        final CraftItemStack result = CraftItemStack.asCraftMirror(this.result());
        final CraftCampfireRecipe recipe = new CraftCampfireRecipe(id, result, CraftRecipe.toBukkit(this.input()), this.experience(), this.cookingTime());
        recipe.setGroup(this.group());
        recipe.setCategory(CraftRecipe.getCategory(this.category()));
        return recipe;
    }
}
