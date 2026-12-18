// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;

public class BlastingRecipe extends CookingRecipe<BlastingRecipe>
{
    public BlastingRecipe(@NotNull final NamespacedKey key, @NotNull final ItemStack result, @NotNull final Material source, final float experience, final int cookingTime) {
        super(key, result, source, experience, cookingTime);
    }
    
    public BlastingRecipe(@NotNull final NamespacedKey key, @NotNull final ItemStack result, @NotNull final RecipeChoice input, final float experience, final int cookingTime) {
        super(key, result, input, experience, cookingTime);
    }
}
