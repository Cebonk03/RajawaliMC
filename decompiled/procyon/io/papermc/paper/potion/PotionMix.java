// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.potion;

import java.util.Objects;
import org.jetbrains.annotations.Contract;
import java.util.function.Predicate;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ItemStack;
import org.bukkit.NamespacedKey;
import org.jspecify.annotations.NullMarked;
import org.bukkit.Keyed;

@NullMarked
public final class PotionMix implements Keyed
{
    private final NamespacedKey key;
    private final ItemStack result;
    private final RecipeChoice input;
    private final RecipeChoice ingredient;
    
    public PotionMix(final NamespacedKey key, final ItemStack result, final RecipeChoice input, final RecipeChoice ingredient) {
        this.key = key;
        this.result = result.clone();
        this.input = input.clone();
        this.ingredient = ingredient.clone();
    }
    
    @Contract(value = "_ -> new", pure = true)
    public static RecipeChoice createPredicateChoice(final Predicate<? super ItemStack> stackPredicate) {
        return new PredicateRecipeChoice(stackPredicate);
    }
    
    @Override
    public NamespacedKey getKey() {
        return this.key;
    }
    
    public ItemStack getResult() {
        return this.result.clone();
    }
    
    public RecipeChoice getInput() {
        return this.input.clone();
    }
    
    public RecipeChoice getIngredient() {
        return this.ingredient.clone();
    }
    
    @Override
    public String toString() {
        return "PotionMix{result=" + String.valueOf(this.result) + ", base=" + String.valueOf(this.input) + ", addition=" + String.valueOf(this.ingredient);
    }
    
    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        final PotionMix potionMix = (PotionMix)o;
        return this.key.equals(potionMix.key) && this.result.equals(potionMix.result) && this.input.equals(potionMix.input) && this.ingredient.equals(potionMix.ingredient);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(this.key, this.result, this.input, this.ingredient);
    }
}
