/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import com.destroystokyo.paper.loottable.LootableBlockInventory;
import org.bukkit.DyeColor;
import org.bukkit.block.Container;
import org.bukkit.block.Lidded;
import org.jetbrains.annotations.Nullable;

public interface ShulkerBox
extends Container,
LootableBlockInventory,
Lidded {
    @Nullable
    public DyeColor getColor();
}

