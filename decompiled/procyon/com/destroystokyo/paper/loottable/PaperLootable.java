// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.loottable;

import org.bukkit.loot.LootTable;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.bukkit.loot.Lootable;

@DefaultQualifier(NonNull.class)
public interface PaperLootable extends Lootable
{
    default void setLootTable(final LootTable table) {
        this.setLootTable(table, this.getSeed());
    }
    
    default void setSeed(final long seed) {
        this.setLootTable(this.getLootTable(), seed);
    }
}
