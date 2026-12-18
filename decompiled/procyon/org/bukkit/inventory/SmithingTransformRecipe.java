// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;

public class SmithingTransformRecipe extends SmithingRecipe
{
    private final RecipeChoice template;
    
    public SmithingTransformRecipe(@NotNull final NamespacedKey key, @NotNull final ItemStack result, @NotNull final RecipeChoice template, @NotNull final RecipeChoice base, @NotNull final RecipeChoice addition) {
        super(key, result, base, addition);
        this.template = ((template == null) ? RecipeChoice.empty() : template.validate(true).clone());
    }
    
    public SmithingTransformRecipe(@NotNull final NamespacedKey key, @NotNull final ItemStack result, @NotNull final RecipeChoice template, @NotNull final RecipeChoice base, @NotNull final RecipeChoice addition, final boolean copyDataComponents) {
        super(key, result, base, addition, copyDataComponents);
        this.template = ((template == null) ? RecipeChoice.empty() : template.validate(true).clone());
    }
    
    @NotNull
    public RecipeChoice getTemplate() {
        return (this.template != null) ? this.template.clone() : null;
    }
}
