// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.potion;

import org.bukkit.inventory.ItemStack;
import java.util.function.Predicate;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.bukkit.inventory.RecipeChoice;

@NullMarked
@ApiStatus.Internal
record PredicateRecipeChoice(Predicate<? super ItemStack> itemStackPredicate) implements RecipeChoice, Cloneable {
    @Deprecated
    @Override
    public ItemStack getItemStack() {
        throw new UnsupportedOperationException("PredicateRecipeChoice does not support this");
    }
    
    @Override
    public RecipeChoice clone() {
        try {
            return (PredicateRecipeChoice)super.clone();
        }
        catch (final CloneNotSupportedException ex) {
            throw new AssertionError((Object)ex);
        }
    }
    
    @Override
    public boolean test(final ItemStack itemStack) {
        return this.itemStackPredicate.test(itemStack);
    }
}
