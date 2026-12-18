// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.inventory;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
record EmptyRecipeChoice() implements RecipeChoice {
    static final RecipeChoice INSTANCE;
    
    @Override
    public ItemStack getItemStack() {
        throw new UnsupportedOperationException("This is an empty RecipeChoice");
    }
    
    @Override
    public RecipeChoice clone() {
        return this;
    }
    
    @Override
    public boolean test(final ItemStack itemStack) {
        return false;
    }
    
    @Override
    public RecipeChoice validate(final boolean allowEmptyRecipes) {
        if (allowEmptyRecipes) {
            return this;
        }
        throw new IllegalArgumentException("empty RecipeChoice isn't allowed here");
    }
    
    static {
        INSTANCE = new EmptyRecipeChoice();
    }
}
