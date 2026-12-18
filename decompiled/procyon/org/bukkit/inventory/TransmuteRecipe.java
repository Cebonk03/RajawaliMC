// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;

public class TransmuteRecipe extends CraftingRecipe implements ComplexRecipe
{
    private final RecipeChoice input;
    private final RecipeChoice material;
    
    public TransmuteRecipe(@NotNull final NamespacedKey key, @NotNull final Material result, @NotNull final RecipeChoice input, @NotNull final RecipeChoice material) {
        super(key, CraftingRecipe.checkResult(new ItemStack(result)));
        this.input = input.validate(false).clone();
        this.material = material.validate(false).clone();
    }
    
    @NotNull
    public RecipeChoice getInput() {
        return this.input.clone();
    }
    
    @NotNull
    public RecipeChoice getMaterial() {
        return this.material.clone();
    }
}
