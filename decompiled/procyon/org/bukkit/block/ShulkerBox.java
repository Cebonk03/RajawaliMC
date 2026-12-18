// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import org.jetbrains.annotations.Nullable;
import org.bukkit.DyeColor;
import com.destroystokyo.paper.loottable.LootableBlockInventory;

public interface ShulkerBox extends Container, LootableBlockInventory, Lidded
{
    @Nullable
    DyeColor getColor();
}
