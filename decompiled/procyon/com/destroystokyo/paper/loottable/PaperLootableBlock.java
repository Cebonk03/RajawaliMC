// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.loottable;

import org.bukkit.craftbukkit.CraftLootTable;
import org.bukkit.loot.LootTable;
import net.minecraft.world.RandomizableContainer;

public interface PaperLootableBlock extends PaperLootable
{
    RandomizableContainer getRandomizableContainer();
    
    default LootTable getLootTable() {
        return CraftLootTable.minecraftToBukkit(this.getRandomizableContainer().getLootTable());
    }
    
    default void setLootTable(final LootTable table, final long seed) {
        this.getRandomizableContainer().setLootTable(CraftLootTable.bukkitToMinecraft(table), seed);
    }
    
    default long getSeed() {
        return this.getRandomizableContainer().getLootTableSeed();
    }
}
