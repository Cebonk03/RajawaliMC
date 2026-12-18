/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import com.destroystokyo.paper.loottable.LootableBlockInventory;
import org.bukkit.block.Container;
import org.bukkit.block.Lidded;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;

public interface Chest
extends Container,
LootableBlockInventory,
Lidded {
    @NotNull
    public Inventory getBlockInventory();

    public boolean isBlocked();
}

