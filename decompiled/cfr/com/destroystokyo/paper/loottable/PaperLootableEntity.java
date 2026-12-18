/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.loottable;

import net.minecraft.world.entity.vehicle.ContainerEntity;
import org.bukkit.craftbukkit.CraftLootTable;
import org.bukkit.loot.LootTable;
import org.bukkit.loot.Lootable;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface PaperLootableEntity
extends Lootable {
    public ContainerEntity getHandle();

    @Override
    default public @Nullable LootTable getLootTable() {
        return CraftLootTable.minecraftToBukkit(this.getHandle().getContainerLootTable());
    }

    @Override
    default public void setLootTable(@Nullable LootTable table, long seed) {
        this.getHandle().setContainerLootTable(CraftLootTable.bukkitToMinecraft(table));
        this.getHandle().setContainerLootTableSeed(seed);
    }

    @Override
    default public long getSeed() {
        return this.getHandle().getContainerLootTableSeed();
    }
}

