/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.loottable;

import com.destroystokyo.paper.loottable.LootableEntityInventory;
import com.destroystokyo.paper.loottable.PaperLootableEntity;
import com.destroystokyo.paper.loottable.PaperLootableInventory;
import com.destroystokyo.paper.loottable.PaperLootableInventoryData;
import net.minecraft.world.level.Level;
import org.bukkit.entity.Entity;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public interface PaperLootableEntityInventory
extends LootableEntityInventory,
PaperLootableInventory,
PaperLootableEntity {
    @Override
    default public Level getNMSWorld() {
        return this.getHandle().level();
    }

    @Override
    default public PaperLootableInventoryData lootableDataForAPI() {
        return this.getHandle().lootableData();
    }

    @Override
    default public Entity getEntity() {
        return ((net.minecraft.world.entity.Entity)((Object)this.getHandle())).getBukkitEntity();
    }
}

