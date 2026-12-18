/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.craftbukkit.inventory.view;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.inventory.StonecutterMenu;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.StonecutterRecipe;
import org.bukkit.craftbukkit.inventory.CraftInventoryView;
import org.bukkit.entity.HumanEntity;
import org.bukkit.inventory.StonecutterInventory;
import org.bukkit.inventory.StonecuttingRecipe;
import org.bukkit.inventory.view.StonecutterView;
import org.jetbrains.annotations.NotNull;

public class CraftStonecutterView
extends CraftInventoryView<StonecutterMenu, StonecutterInventory>
implements StonecutterView {
    private static transient /* synthetic */ String LkuHDzlhnG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public CraftStonecutterView(HumanEntity player, StonecutterInventory viewing, StonecutterMenu container) {
        super(player, viewing, container);
    }

    @Override
    public int getSelectedRecipeIndex() {
        return ((StonecutterMenu)this.container).getSelectedRecipeIndex();
    }

    @Override
    @NotNull
    public List<StonecuttingRecipe> getRecipes() {
        ArrayList<StonecuttingRecipe> recipes = new ArrayList<StonecuttingRecipe>();
        for (SelectableRecipe.SingleInputEntry<StonecutterRecipe> recipe : ((StonecutterMenu)this.container).getVisibleRecipes().entries()) {
            recipe.recipe().recipe().map(RecipeHolder::toBukkitRecipe).ifPresent(bukkit -> recipes.add((StonecuttingRecipe)bukkit));
        }
        return recipes;
    }

    @Override
    public int getRecipeAmount() {
        return ((StonecutterMenu)this.container).getNumberOfVisibleRecipes();
    }
}

