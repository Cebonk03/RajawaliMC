// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.inventory.view;

import org.jetbrains.annotations.NotNull;
import java.util.Iterator;
import org.bukkit.inventory.Recipe;
import java.util.function.Function;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import net.minecraft.world.item.crafting.SelectableRecipe;
import java.util.ArrayList;
import org.bukkit.inventory.StonecuttingRecipe;
import java.util.List;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.view.StonecutterView;
import org.bukkit.inventory.StonecutterInventory;
import net.minecraft.world.inventory.StonecutterMenu;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;

public class CraftStonecutterView extends CraftInventoryView<StonecutterMenu, StonecutterInventory> implements StonecutterView
{
    public CraftStonecutterView(final HumanEntity player, final StonecutterInventory viewing, final StonecutterMenu container) {
        super(player, viewing, container);
    }
    
    @Override
    public int getSelectedRecipeIndex() {
        return ((StonecutterMenu)super.container).getSelectedRecipeIndex();
    }
    
    @NotNull
    @Override
    public List<StonecuttingRecipe> getRecipes() {
        final List<StonecuttingRecipe> recipes = new ArrayList<StonecuttingRecipe>();
        for (final SelectableRecipe.SingleInputEntry<StonecutterRecipe> recipe : ((StonecutterMenu)super.container).getVisibleRecipes().entries()) {
            recipe.recipe().recipe().map((Function<? super RecipeHolder<StonecutterRecipe>, ?>)RecipeHolder::toBukkitRecipe).ifPresent(bukkit -> recipes.add(bukkit));
        }
        return recipes;
    }
    
    @Override
    public int getRecipeAmount() {
        return ((StonecutterMenu)super.container).getNumberOfVisibleRecipes();
    }
}
