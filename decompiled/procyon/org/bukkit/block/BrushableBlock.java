// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;
import org.bukkit.loot.Lootable;

public interface BrushableBlock extends Lootable, TileState
{
    @NotNull
    ItemStack getItem();
    
    void setItem(@Nullable final ItemStack p0);
}
