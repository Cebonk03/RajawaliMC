/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.loottable;

import com.destroystokyo.paper.loottable.PaperLootable;
import net.minecraft.world.RandomizableContainer;
import org.bukkit.craftbukkit.CraftLootTable;
import org.bukkit.loot.LootTable;
import org.checkerframework.checker.nullness.qual.Nullable;

public interface PaperLootableBlock
extends PaperLootable {
    public RandomizableContainer getRandomizableContainer();

    @Override
    default public @Nullable LootTable getLootTable() {
        return CraftLootTable.minecraftToBukkit(this.getRandomizableContainer().getLootTable());
    }

    @Override
    default public void setLootTable(@Nullable LootTable table, long seed) {
        this.getRandomizableContainer().setLootTable(CraftLootTable.bukkitToMinecraft(table), seed);
    }

    @Override
    default public long getSeed() {
        return this.getRandomizableContainer().getLootTableSeed();
    }
}

