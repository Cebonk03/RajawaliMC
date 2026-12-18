// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.loottable;

import org.bukkit.craftbukkit.CraftLootTable;
import org.bukkit.loot.LootTable;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import org.bukkit.loot.Lootable;

public interface PaperLootableEntity extends Lootable
{
    ContainerEntity getHandle();
    
    default LootTable getLootTable() {
        return CraftLootTable.minecraftToBukkit(this.getHandle().getContainerLootTable());
    }
    
    default void setLootTable(final LootTable table, final long seed) {
        this.getHandle().setContainerLootTable(CraftLootTable.bukkitToMinecraft(table));
        this.getHandle().setContainerLootTableSeed(seed);
    }
    
    default long getSeed() {
        return this.getHandle().getContainerLootTableSeed();
    }
}
