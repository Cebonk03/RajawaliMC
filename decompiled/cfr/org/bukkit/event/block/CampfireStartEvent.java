/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.block;

import org.bukkit.block.Block;
import org.bukkit.event.block.InventoryBlockStartEvent;
import org.bukkit.inventory.CampfireRecipe;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.Experimental
public class CampfireStartEvent
extends InventoryBlockStartEvent {
    private final CampfireRecipe campfireRecipe;
    private int cookingTime;
    private static transient /* synthetic */ String mkyDCOzABr = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public CampfireStartEvent(@NotNull Block campfire, @NotNull ItemStack source, @NotNull CampfireRecipe recipe) {
        super(campfire, source);
        this.cookingTime = recipe.getCookingTime();
        this.campfireRecipe = recipe;
    }

    @NotNull
    public CampfireRecipe getRecipe() {
        return this.campfireRecipe;
    }

    public int getTotalCookTime() {
        return this.cookingTime;
    }

    public void setTotalCookTime(int cookTime) {
        this.cookingTime = cookTime;
    }
}

