// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.jetbrains.annotations.Nullable;
import org.bukkit.inventory.CookingRecipe;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockCookEvent;

public class FurnaceSmeltEvent extends BlockCookEvent
{
    @Deprecated(forRemoval = true)
    @ApiStatus.Internal
    public FurnaceSmeltEvent(@NotNull final Block furnace, @NotNull final ItemStack source, @NotNull final ItemStack result) {
        super(furnace, source, result);
    }
    
    @ApiStatus.Internal
    public FurnaceSmeltEvent(@NotNull final Block furnace, @NotNull final ItemStack source, @NotNull final ItemStack result, @Nullable final CookingRecipe<?> recipe) {
        super(furnace, source, result, recipe);
    }
}
