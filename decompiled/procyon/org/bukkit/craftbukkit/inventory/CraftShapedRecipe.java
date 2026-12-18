// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import com.google.common.collect.Maps;
import java.util.function.Predicate;
import java.util.Objects;
import java.util.Iterator;
import java.util.Map;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ItemStack;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ShapedRecipe;

public class CraftShapedRecipe extends ShapedRecipe implements CraftRecipe
{
    private net.minecraft.world.item.crafting.ShapedRecipe recipe;
    
    public CraftShapedRecipe(final NamespacedKey key, final ItemStack result) {
        super(key, result);
    }
    
    public CraftShapedRecipe(final NamespacedKey key, final ItemStack result, final net.minecraft.world.item.crafting.ShapedRecipe recipe) {
        this(key, result);
        this.recipe = recipe;
    }
    
    public static CraftShapedRecipe fromBukkitRecipe(final ShapedRecipe recipe) {
        if (recipe instanceof final CraftShapedRecipe craftShapedRecipe) {
            return craftShapedRecipe;
        }
        final CraftShapedRecipe ret = new CraftShapedRecipe(recipe.getKey(), recipe.getResult());
        ret.setGroup(recipe.getGroup());
        ret.setCategory(recipe.getCategory());
        final String[] shape = recipe.getShape();
        ret.shape(shape);
        final Map<Character, RecipeChoice> ingredientMap = recipe.getChoiceMap();
        for (final char c : ingredientMap.keySet()) {
            final RecipeChoice stack = ingredientMap.get(c);
            if (stack != null) {
                ret.setIngredient(c, stack);
            }
        }
        return ret;
    }
    
    @Override
    public void addToCraftingManager() {
        final Map<Character, RecipeChoice> ingred = this.getChoiceMap();
        final String[] shape = replaceUndefinedIngredientsWithEmpty(this.getShape(), ingred);
        ingred.values().removeIf(Objects::isNull);
        final Map<Character, Ingredient> data = Maps.transformValues(ingred, bukkit -> this.toNMS(bukkit, false));
        final ShapedRecipePattern pattern = ShapedRecipePattern.of(data, shape);
        MinecraftServer.getServer().getRecipeManager().addRecipe(new RecipeHolder<Object>(CraftRecipe.toMinecraft(this.getKey()), new net.minecraft.world.item.crafting.ShapedRecipe(this.getGroup(), CraftRecipe.getCategory(this.getCategory()), pattern, CraftItemStack.asNMSCopy(this.getResult()))));
    }
    
    private static String[] replaceUndefinedIngredientsWithEmpty(final String[] shape, final Map<Character, RecipeChoice> ingredients) {
        for (int i = 0; i < shape.length; ++i) {
            final String row = shape[i];
            final StringBuilder filteredRow = new StringBuilder(row.length());
            for (final char character : row.toCharArray()) {
                filteredRow.append((ingredients.get(character) == null) ? ' ' : character);
            }
            shape[i] = filteredRow.toString();
        }
        return shape;
    }
}
