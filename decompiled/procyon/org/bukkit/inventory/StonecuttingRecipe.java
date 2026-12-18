// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import com.google.common.base.Preconditions;
import java.util.Collections;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import org.bukkit.Keyed;

public class StonecuttingRecipe implements Recipe, Keyed
{
    private final NamespacedKey key;
    private ItemStack output;
    private RecipeChoice ingredient;
    private String group;
    
    public StonecuttingRecipe(@NotNull final NamespacedKey key, @NotNull final ItemStack result, @NotNull final Material source) {
        this(key, result, new RecipeChoice.MaterialChoice(Collections.singletonList(source)));
    }
    
    public StonecuttingRecipe(@NotNull final NamespacedKey key, @NotNull final ItemStack result, @NotNull final RecipeChoice input) {
        this.group = "";
        Preconditions.checkArgument(!result.isEmpty(), (Object)"Recipe cannot have an empty result.");
        this.key = key;
        this.output = new ItemStack(result);
        this.ingredient = input.validate(false).clone();
    }
    
    @NotNull
    public StonecuttingRecipe setInput(@NotNull final Material input) {
        this.ingredient = new RecipeChoice.MaterialChoice(Collections.singletonList(input));
        return this;
    }
    
    @Deprecated
    @NotNull
    public ItemStack getInput() {
        return this.ingredient.getItemStack();
    }
    
    @NotNull
    public StonecuttingRecipe setInputChoice(@NotNull final RecipeChoice input) {
        this.ingredient = input.validate(false).clone();
        return this;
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
}
