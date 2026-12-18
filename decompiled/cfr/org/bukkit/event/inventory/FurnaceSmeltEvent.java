/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.inventory;

import org.bukkit.block.Block;
import org.bukkit.event.block.BlockCookEvent;
import org.bukkit.inventory.CookingRecipe;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FurnaceSmeltEvent
extends BlockCookEvent {
    private static transient /* synthetic */ String FuTvuJzqxK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Deprecated(forRemoval=true)
    @ApiStatus.Internal
    public FurnaceSmeltEvent(@NotNull Block furnace, @NotNull ItemStack source, @NotNull ItemStack result) {
        super(furnace, source, result);
    }

    @ApiStatus.Internal
    public FurnaceSmeltEvent(@NotNull Block furnace, @NotNull ItemStack source, @NotNull ItemStack result, @Nullable CookingRecipe<?> recipe) {
        super(furnace, source, result, recipe);
    }
}

