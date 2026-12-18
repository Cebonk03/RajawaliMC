/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.loottable;

import org.bukkit.loot.LootTable;
import org.bukkit.loot.Lootable;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public interface PaperLootable
extends Lootable {
    @Override
    default public void setLootTable(@Nullable LootTable table) {
        this.setLootTable(table, this.getSeed());
    }

    @Override
    default public void setSeed(long seed) {
        this.setLootTable(this.getLootTable(), seed);
    }
}

