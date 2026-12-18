// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.potion;

import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;

record PaperPotionMix(ItemStack result, Predicate<ItemStack> input, Predicate<ItemStack> ingredient) {
    public PaperPotionMix(final PotionMix potionMix) {
        this(CraftItemStack.asNMSCopy(potionMix.getResult()), convert(potionMix.getInput()), convert(potionMix.getIngredient()));
    }
    
    static Predicate<ItemStack> convert(final RecipeChoice choice) {
        if (choice instanceof final PredicateRecipeChoice predicateRecipeChoice) {
            return stack -> predicateRecipeChoice.test(CraftItemStack.asBukkitCopy(stack));
        }
        return CraftRecipe.toIngredient(choice, true);
    }
}
