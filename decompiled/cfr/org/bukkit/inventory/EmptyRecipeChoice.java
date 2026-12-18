/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
record EmptyRecipeChoice() implements RecipeChoice
{
    static final RecipeChoice INSTANCE = new EmptyRecipeChoice();
    private static transient /* synthetic */ String GOHiskAEGn = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public ItemStack getItemStack() {
        throw new UnsupportedOperationException("This is an empty RecipeChoice");
    }

    @Override
    public RecipeChoice clone() {
        return this;
    }

    @Override
    public boolean test(ItemStack itemStack) {
        return false;
    }

    @Override
    public RecipeChoice validate(boolean allowEmptyRecipes) {
        if (allowEmptyRecipes) {
            return this;
        }
        throw new IllegalArgumentException("empty RecipeChoice isn't allowed here");
    }
}

