/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.world.item.crafting;

import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.DecoratedPotRecipe;

final class RecipeSerializer$$Lambda
implements CustomRecipe.Serializer.Factory {
    private static transient /* synthetic */ String iPNcKqtFJP = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    private RecipeSerializer$$Lambda() {
    }

    public CraftingRecipe create(CraftingBookCategory craftingBookCategory) {
        return new DecoratedPotRecipe(craftingBookCategory);
    }
}

