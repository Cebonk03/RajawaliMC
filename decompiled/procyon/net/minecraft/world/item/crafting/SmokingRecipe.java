// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import org.bukkit.craftbukkit.inventory.CraftSmokingRecipe;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.NamespacedKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class SmokingRecipe extends AbstractCookingRecipe
{
    public SmokingRecipe(final String group, final CookingBookCategory category, final Ingredient ingredient, final ItemStack result, final float experience, final int cookingTime) {
        super(group, category, ingredient, result, experience, cookingTime);
    }
    
    @Override
    protected Item furnaceIcon() {
        return Items.SMOKER;
    }
    
    @Override
    public RecipeType<SmokingRecipe> getType() {
        return RecipeType.SMOKING;
    }
    
    @Override
    public RecipeSerializer<SmokingRecipe> getSerializer() {
        return RecipeSerializer.SMOKING_RECIPE;
    }
    
    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.SMOKER_FOOD;
    }
    
    @Override
    public org.bukkit.inventory.Recipe toBukkitRecipe(final NamespacedKey id) {
        final CraftItemStack result = CraftItemStack.asCraftMirror(this.result());
        final CraftSmokingRecipe recipe = new CraftSmokingRecipe(id, result, CraftRecipe.toBukkit(this.input()), this.experience(), this.cookingTime());
        recipe.setGroup(this.group());
        recipe.setCategory(CraftRecipe.getCategory(this.category()));
        return recipe;
    }
}
