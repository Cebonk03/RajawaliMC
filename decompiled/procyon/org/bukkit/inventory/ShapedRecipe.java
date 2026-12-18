// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import java.util.Iterator;
import java.util.Collections;
import org.bukkit.Material;
import org.bukkit.material.MaterialData;
import com.google.common.base.Preconditions;
import java.util.HashMap;
import org.bukkit.NamespacedKey;
import org.jetbrains.annotations.NotNull;
import java.util.Map;

public class ShapedRecipe extends CraftingRecipe
{
    private String[] rows;
    private Map<Character, RecipeChoice> ingredients;
    
    @Deprecated(since = "1.12")
    public ShapedRecipe(@NotNull final ItemStack result) {
        this(NamespacedKey.randomKey(), result);
        new Throwable("Warning: A plugin is creating a recipe using a Deprecated method. This will cause you to receive warnings stating 'Tried to load unrecognized recipe: bukkit:<ID>'. Please ask the author to give their recipe a static key using NamespacedKey.").printStackTrace();
    }
    
    public ShapedRecipe(@NotNull final NamespacedKey key, @NotNull final ItemStack result) {
        super(key, CraftingRecipe.checkResult(result));
        this.ingredients = new HashMap<Character, RecipeChoice>();
    }
    
    @NotNull
    public ShapedRecipe shape(@NotNull final String... shape) {
        Preconditions.checkArgument(shape != null, (Object)"Must provide a shape");
        Preconditions.checkArgument(shape.length > 0 && shape.length < 4, "Crafting recipes should be 1, 2 or 3 rows, not ", shape.length);
        int lastLen = -1;
        for (final String row : shape) {
            Preconditions.checkArgument(row != null, (Object)"Shape cannot have null rows");
            Preconditions.checkArgument(row.length() > 0 && row.length() < 4, "Crafting rows should be 1, 2, or 3 characters, not ", row.length());
            Preconditions.checkArgument(lastLen == -1 || lastLen == row.length(), (Object)"Crafting recipes must be rectangular");
            lastLen = row.length();
        }
        this.rows = new String[shape.length];
        for (int i = 0; i < shape.length; ++i) {
            this.rows[i] = shape[i];
        }
        final HashMap<Character, RecipeChoice> newIngredients = new HashMap<Character, RecipeChoice>();
        for (final String row2 : shape) {
            for (final char c : row2.toCharArray()) {
                if (c != ' ') {
                    newIngredients.put(c, this.ingredients.get(c));
                }
            }
        }
        this.ingredients = newIngredients;
        return this;
    }
    
    @Deprecated
    @NotNull
    public ShapedRecipe setIngredient(final char key, @NotNull final MaterialData ingredient) {
        return this.setIngredient(key, ingredient.getItemType(), ingredient.getData());
    }
    
    @NotNull
    public ShapedRecipe setIngredient(final char key, @NotNull final Material ingredient) {
        return this.setIngredient(key, ingredient, 0);
    }
    
    @Deprecated(since = "1.6.2")
    @NotNull
    public ShapedRecipe setIngredient(final char key, @NotNull final Material ingredient, int raw) {
        Preconditions.checkArgument(key != ' ', (Object)"Space in recipe shape must represent no ingredient");
        Preconditions.checkArgument(this.ingredients.containsKey(key), "Symbol does not appear in the shape:", key);
        if (raw == -1) {
            raw = 32767;
        }
        this.ingredients.put(key, new RecipeChoice.MaterialChoice(Collections.singletonList(ingredient)));
        return this;
    }
    
    @NotNull
    public ShapedRecipe setIngredient(final char key, @NotNull final RecipeChoice ingredient) {
        Preconditions.checkArgument(key != ' ', (Object)"Space in recipe shape must represent no ingredient");
        Preconditions.checkArgument(this.ingredients.containsKey(key), "Symbol does not appear in the shape:", key);
        this.ingredients.put(key, ingredient.validate(false).clone());
        return this;
    }
    
    @NotNull
    public ShapedRecipe setIngredient(final char key, @NotNull final ItemStack item) {
        Preconditions.checkArgument(!item.getType().isAir(), (Object)"Item cannot be air");
        return this.setIngredient(key, new RecipeChoice.ExactChoice(item.clone()));
    }
    
    @Deprecated
    @NotNull
    public Map<Character, ItemStack> getIngredientMap() {
        final HashMap<Character, ItemStack> result = new HashMap<Character, ItemStack>();
        for (final Map.Entry<Character, RecipeChoice> ingredient : this.ingredients.entrySet()) {
            if (ingredient.getValue() == null) {
                result.put(ingredient.getKey(), null);
            }
            else {
                result.put(ingredient.getKey(), ingredient.getValue().getItemStack().clone());
            }
        }
        return result;
    }
    
    @NotNull
    public Map<Character, RecipeChoice> getChoiceMap() {
        final Map<Character, RecipeChoice> result = new HashMap<Character, RecipeChoice>();
        for (final Map.Entry<Character, RecipeChoice> ingredient : this.ingredients.entrySet()) {
            if (ingredient.getValue() == null) {
                result.put(ingredient.getKey(), null);
            }
            else {
                result.put(ingredient.getKey(), ingredient.getValue().clone());
            }
        }
        return result;
    }
    
    @NotNull
    public String[] getShape() {
        return this.rows.clone();
    }
}
