// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.ApiStatus;
import com.google.common.base.Preconditions;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.NamespacedKey;
import org.bukkit.Keyed;

public class SmithingRecipe implements Recipe, Keyed
{
    private final NamespacedKey key;
    private final ItemStack result;
    private final RecipeChoice base;
    private final RecipeChoice addition;
    private final boolean copyDataComponents;
    
    @Deprecated(since = "1.20.1")
    public SmithingRecipe(@NotNull final NamespacedKey key, @NotNull final ItemStack result, @Nullable final RecipeChoice base, @Nullable final RecipeChoice addition) {
        this(key, result, base, addition, true);
    }
    
    @Deprecated
    public SmithingRecipe(@NotNull final NamespacedKey key, @NotNull final ItemStack result, @Nullable final RecipeChoice base, @Nullable final RecipeChoice addition, final boolean copyDataComponents) {
        Preconditions.checkArgument(!result.isEmpty() || this instanceof ComplexRecipe, (Object)"Recipe cannot have an empty result.");
        this.copyDataComponents = copyDataComponents;
        this.key = key;
        this.result = result;
        this.base = ((base == null) ? RecipeChoice.empty() : base.validate(true).clone());
        this.addition = ((addition == null) ? RecipeChoice.empty() : addition.validate(true).clone());
    }
    
    @NotNull
    public RecipeChoice getBase() {
        return (this.base != null) ? this.base.clone() : null;
    }
    
    @NotNull
    public RecipeChoice getAddition() {
        return (this.addition != null) ? this.addition.clone() : null;
    }
    
    @NotNull
    @Override
    public ItemStack getResult() {
        return this.result.clone();
    }
    
    @NotNull
    @Override
    public NamespacedKey getKey() {
        return this.key;
    }
    
    @ApiStatus.Obsolete(since = "1.20.5")
    public boolean willCopyNbt() {
        return this.willCopyDataComponents();
    }
    
    public boolean willCopyDataComponents() {
        return this.copyDataComponents;
    }
}
