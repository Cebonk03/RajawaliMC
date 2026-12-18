/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.inventory;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ComplexRecipe;
import org.bukkit.inventory.CraftingRecipe;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.jetbrains.annotations.NotNull;

public class TransmuteRecipe
extends CraftingRecipe
implements ComplexRecipe {
    private final RecipeChoice input;
    private final RecipeChoice material;
    private static transient /* synthetic */ String HFyIlggSxd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public TransmuteRecipe(@NotNull NamespacedKey key, @NotNull Material result, @NotNull RecipeChoice input, @NotNull RecipeChoice material) {
        super(key, TransmuteRecipe.checkResult(new ItemStack(result)));
        this.input = input.validate(false).clone();
        this.material = material.validate(false).clone();
    }

    @NotNull
    public RecipeChoice getInput() {
        return this.input.clone();
    }

    @NotNull
    public RecipeChoice getMaterial() {
        return this.material.clone();
    }
}

