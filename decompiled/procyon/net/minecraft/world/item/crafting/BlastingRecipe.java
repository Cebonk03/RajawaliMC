// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.item.crafting;

import org.bukkit.craftbukkit.inventory.CraftBlastingRecipe;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.NamespacedKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class BlastingRecipe extends AbstractCookingRecipe
{
    public BlastingRecipe(final String group, final CookingBookCategory category, final Ingredient ingredient, final ItemStack result, final float experience, final int cookingTime) {
        super(group, category, ingredient, result, experience, cookingTime);
    }
    
    @Override
    protected Item furnaceIcon() {
        return Items.BLAST_FURNACE;
    }
    
    @Override
    public RecipeSerializer<BlastingRecipe> getSerializer() {
        return RecipeSerializer.BLASTING_RECIPE;
    }
    
    @Override
    public RecipeType<BlastingRecipe> getType() {
        return RecipeType.BLASTING;
    }
    
    @Override
    public RecipeBookCategory recipeBookCategory() {
        return switch (this.category()) {
            default -> throw new MatchException(null, null);
            case BLOCKS -> RecipeBookCategories.BLAST_FURNACE_BLOCKS;
            case FOOD,  MISC -> RecipeBookCategories.BLAST_FURNACE_MISC;
        };
    }
    
    @Override
    public org.bukkit.inventory.Recipe toBukkitRecipe(final NamespacedKey id) {
        final CraftItemStack result = CraftItemStack.asCraftMirror(this.result());
        final CraftBlastingRecipe recipe = new CraftBlastingRecipe(id, result, CraftRecipe.toBukkit(this.input()), this.experience(), this.cookingTime());
        recipe.setGroup(this.group());
        recipe.setCategory(CraftRecipe.getCategory(this.category()));
        return recipe;
    }
}
