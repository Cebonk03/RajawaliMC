// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.loottable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.block.Block;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public interface PaperLootableBlockInventory extends LootableBlockInventory, PaperLootableInventory, PaperLootableBlock
{
    default PaperLootableInventoryData lootableDataForAPI() {
        return Objects.requireNonNull(this.getRandomizableContainer().lootableData(), "Can only manage loot tables on tile entities with lootableData");
    }
    
    default Block getBlock() {
        final BlockPos position = this.getRandomizableContainer().getBlockPos();
        return CraftBlock.at(this.getNMSWorld(), position);
    }
}
