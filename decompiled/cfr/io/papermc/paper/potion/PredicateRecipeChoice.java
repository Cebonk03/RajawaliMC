/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.potion;

import java.util.function.Predicate;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
@ApiStatus.Internal
record PredicateRecipeChoice(Predicate<? super ItemStack> itemStackPredicate) implements RecipeChoice,
Cloneable
{
    private static transient /* synthetic */ String EuQotUaAfM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    @Deprecated
    public ItemStack getItemStack() {
        throw new UnsupportedOperationException("PredicateRecipeChoice does not support this");
    }

    @Override
    public RecipeChoice clone() {
        try {
            return (PredicateRecipeChoice)super.clone();
        }
        catch (CloneNotSupportedException ex) {
            throw new AssertionError((Object)ex);
        }
    }

    @Override
    public boolean test(ItemStack itemStack) {
        return this.itemStackPredicate.test(itemStack);
    }
}

