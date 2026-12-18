// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.loot;

import org.jetbrains.annotations.Nullable;

public interface Lootable
{
    void setLootTable(@Nullable final LootTable p0);
    
    @Nullable
    LootTable getLootTable();
    
    void setLootTable(@Nullable final LootTable p0, final long p1);
    
    default boolean hasLootTable() {
        return this.getLootTable() != null;
    }
    
    default void clearLootTable() {
        this.setLootTable(null);
    }
    
    void setSeed(final long p0);
    
    long getSeed();
}
