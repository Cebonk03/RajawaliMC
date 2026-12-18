/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.loot;

import org.bukkit.loot.LootTable;
import org.jetbrains.annotations.Nullable;

public interface Lootable {
    public void setLootTable(@Nullable LootTable var1);

    @Nullable
    public LootTable getLootTable();

    public void setLootTable(@Nullable LootTable var1, long var2);

    default public boolean hasLootTable() {
        return this.getLootTable() != null;
    }

    default public void clearLootTable() {
        this.setLootTable(null);
    }

    public void setSeed(long var1);

    public long getSeed();
}

