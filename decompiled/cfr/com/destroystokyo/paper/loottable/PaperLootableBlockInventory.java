/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.loottable;

import com.destroystokyo.paper.loottable.LootableBlockInventory;
import com.destroystokyo.paper.loottable.PaperLootableBlock;
import com.destroystokyo.paper.loottable.PaperLootableInventory;
import com.destroystokyo.paper.loottable.PaperLootableInventoryData;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public interface PaperLootableBlockInventory
extends LootableBlockInventory,
PaperLootableInventory,
PaperLootableBlock {
    @Override
    default public PaperLootableInventoryData lootableDataForAPI() {
        return Objects.requireNonNull(this.getRandomizableContainer().lootableData(), "Can only manage loot tables on tile entities with lootableData");
    }

    @Override
    default public Block getBlock() {
        BlockPos position = this.getRandomizableContainer().getBlockPos();
        return CraftBlock.at(this.getNMSWorld(), position);
    }
}

