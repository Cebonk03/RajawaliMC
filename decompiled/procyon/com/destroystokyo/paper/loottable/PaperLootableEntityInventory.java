// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.loottable;

import org.bukkit.entity.Entity;
import net.minecraft.world.level.Level;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public interface PaperLootableEntityInventory extends LootableEntityInventory, PaperLootableInventory, PaperLootableEntity
{
    default Level getNMSWorld() {
        return this.getHandle().level();
    }
    
    default PaperLootableInventoryData lootableDataForAPI() {
        return this.getHandle().lootableData();
    }
    
    default Entity getEntity() {
        return ((net.minecraft.world.entity.Entity)this.getHandle()).getBukkitEntity();
    }
}
