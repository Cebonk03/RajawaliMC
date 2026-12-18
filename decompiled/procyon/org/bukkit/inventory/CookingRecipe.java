// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import com.google.common.base.Preconditions;
import java.util.Collections;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.recipe.CookingBookCategory;
import org.bukkit.NamespacedKey;
import org.bukkit.Keyed;

public abstract class CookingRecipe<T extends CookingRecipe> implements Recipe, Keyed
{
    private final NamespacedKey key;
    private ItemStack output;
    private RecipeChoice ingredient;
    private float experience;
    private int cookingTime;
    private String group;
    private CookingBookCategory category;
    
    public CookingRecipe(@NotNull final NamespacedKey key, @NotNull final ItemStack result, @NotNull final Material source, final float experience, final int cookingTime) {
        this(key, result, new RecipeChoice.MaterialChoice(Collections.singletonList(source)), experience, cookingTime);
    }
    
    public CookingRecipe(@NotNull final NamespacedKey key, @NotNull final ItemStack result, @NotNull final RecipeChoice input, final float experience, final int cookingTime) {
        this.group = "";
        this.category = CookingBookCategory.MISC;
        Preconditions.checkArgument(!result.isEmpty(), (Object)"Recipe cannot have an empty result.");
        this.key = key;
        this.output = new ItemStack(result);
        this.ingredient = input.validate(false).clone();
        this.experience = experience;
        this.cookingTime = cookingTime;
    }
    
    @NotNull
    public CookingRecipe setInput(@NotNull final Material input) {
        this.ingredient = new RecipeChoice.MaterialChoice(Collections.singletonList(input));
        return this;
    }
    
    @Deprecated
    @NotNull
    public ItemStack getInput() {
        return this.ingredient.getItemStack();
    }
    
    @NotNull
    public T setInputChoice(@NotNull final RecipeChoice input) {
        this.ingredient = input.validate(false).clone();
        return (T)this;
    }
    
    @NotNull
    public RecipeChoice getInputChoice() {
        return this.ingredient.clone();
    }
    
    @NotNull
    @Override
    public ItemStack getResult() {
        return this.output.clone();
    }
    
    public void setExperience(final float experience) {
        this.experience = experience;
    }
    
    public float getExperience() {
        return this.experience;
    }
    
    public void setCookingTime(final int cookingTime) {
        Preconditions.checkArgument(cookingTime >= 0, (Object)"cookingTime must be >= 0");
        this.cookingTime = cookingTime;
    }
    
    public int getCookingTime() {
        return this.cookingTime;
    }
    
    @NotNull
    @Override
    public NamespacedKey getKey() {
        return this.key;
    }
    
    @NotNull
    public String getGroup() {
        return this.group;
    }
    
    public void setGroup(@NotNull final String group) {
        Preconditions.checkArgument(group != null, (Object)"group cannot be null");
        this.group = group;
    }
    
    @NotNull
    public CookingBookCategory getCategory() {
        return this.category;
    }
    
    public void setCategory(@NotNull final CookingBookCategory category) {
        Preconditions.checkArgument(category != null, (Object)"category cannot be null");
        this.category = category;
    }
}
