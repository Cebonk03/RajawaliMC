/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.loottable;

import com.destroystokyo.paper.loottable.LootableInventory;
import org.bukkit.block.Block;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface LootableBlockInventory
extends LootableInventory {
    public Block getBlock();
}

