// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import org.bukkit.craftbukkit.util.CraftNamespacedKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.recipe.CookingBookCategory;
import org.bukkit.inventory.recipe.CraftingBookCategory;
import org.bukkit.Material;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.item.Item;
import org.bukkit.inventory.ItemStack;
import java.util.ArrayList;
import java.util.function.Function;
import com.google.common.base.Preconditions;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.Optional;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.Recipe;

public interface CraftRecipe extends Recipe
{
    void addToCraftingManager();
    
    default Optional<Ingredient> toNMSOptional(final RecipeChoice bukkit, final boolean requireNotEmpty) {
        return (bukkit == null || bukkit == RecipeChoice.empty()) ? Optional.empty() : Optional.of(this.toNMS(bukkit, requireNotEmpty));
    }
    
    default Ingredient toNMS(final RecipeChoice bukkit, final boolean requireNotEmpty) {
        return toIngredient(bukkit, requireNotEmpty);
    }
    
    default Ingredient toIngredient(final RecipeChoice bukkit, final boolean requireNotEmpty) {
        Ingredient stack;
        if (bukkit == null) {
            stack = Ingredient.of(new ItemLike[0]);
        }
        else if (bukkit instanceof final RecipeChoice.MaterialChoice materialChoice) {
            stack = Ingredient.of(materialChoice.getChoices().stream().map(mat -> CraftItemType.bukkitToMinecraft(mat)));
        }
        else if (bukkit instanceof final RecipeChoice.ExactChoice exactChoice) {
            stack = Ingredient.ofStacks(exactChoice.getChoices().stream().map(mat -> CraftItemStack.asNMSCopy(mat)).toList());
        }
        else {
            if (bukkit == RecipeChoice.empty()) {
                throw new IllegalArgumentException("This ingredient cannot be empty");
            }
            throw new IllegalArgumentException("Unknown recipe stack instance " + String.valueOf(bukkit));
        }
        if (requireNotEmpty) {
            Preconditions.checkArgument(!stack.isEmpty(), (Object)"Recipe requires at least one non-air choice");
        }
        return stack;
    }
    
    default RecipeChoice toBukkit(final Optional<Ingredient> list) {
        return list.map((Function<? super Ingredient, ? extends RecipeChoice>)CraftRecipe::toBukkit).orElse(RecipeChoice.empty());
    }
    
    default RecipeChoice toBukkit(final Ingredient list) {
        if (list.isEmpty()) {
            return RecipeChoice.empty();
        }
        net.minecraft.world.item.ItemStack i = null;
        if (list.isExact()) {
            final List<ItemStack> choices = new ArrayList<ItemStack>(list.itemStacks().size());
            final Iterator<net.minecraft.world.item.ItemStack> iterator = list.itemStacks().iterator();
            while (iterator.hasNext()) {
                i = iterator.next();
                choices.add(CraftItemStack.asBukkitCopy(i));
            }
            return new RecipeChoice.ExactChoice(choices);
        }
        final List<Material> choices2 = list.items().map(i -> CraftItemType.minecraftToBukkit(i.value())).toList();
        return new RecipeChoice.MaterialChoice(choices2);
    }
    
    default net.minecraft.world.item.crafting.CraftingBookCategory getCategory(final CraftingBookCategory bukkit) {
        return net.minecraft.world.item.crafting.CraftingBookCategory.valueOf(bukkit.name());
    }
    
    default CraftingBookCategory getCategory(final net.minecraft.world.item.crafting.CraftingBookCategory nms) {
        return CraftingBookCategory.valueOf(nms.name());
    }
    
    default net.minecraft.world.item.crafting.CookingBookCategory getCategory(final CookingBookCategory bukkit) {
        return net.minecraft.world.item.crafting.CookingBookCategory.valueOf(bukkit.name());
    }
    
    default CookingBookCategory getCategory(final net.minecraft.world.item.crafting.CookingBookCategory nms) {
        return CookingBookCategory.valueOf(nms.name());
    }
    
    default ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> toMinecraft(final NamespacedKey key) {
        return ResourceKey.create((ResourceKey<? extends Registry<net.minecraft.world.item.crafting.Recipe<?>>>)Registries.RECIPE, CraftNamespacedKey.toMinecraft(key));
    }
}
