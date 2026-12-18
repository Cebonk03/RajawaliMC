/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.potion;

import io.papermc.paper.potion.PotionMix;
import io.papermc.paper.potion.PredicateRecipeChoice;
import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.inventory.CraftRecipe;
import org.bukkit.inventory.RecipeChoice;

public record PaperPotionMix(ItemStack result, Predicate<ItemStack> input, Predicate<ItemStack> ingredient) {
    private static transient /* synthetic */ String yqFhAxHbYJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperPotionMix(PotionMix potionMix) {
        this(CraftItemStack.asNMSCopy(potionMix.getResult()), PaperPotionMix.convert(potionMix.getInput()), PaperPotionMix.convert(potionMix.getIngredient()));
    }

    static Predicate<ItemStack> convert(RecipeChoice choice) {
        if (choice instanceof PredicateRecipeChoice) {
            PredicateRecipeChoice predicateRecipeChoice = (PredicateRecipeChoice)choice;
            return stack -> predicateRecipeChoice.test(CraftItemStack.asBukkitCopy(stack));
        }
        return CraftRecipe.toIngredient(choice, true);
    }
}

