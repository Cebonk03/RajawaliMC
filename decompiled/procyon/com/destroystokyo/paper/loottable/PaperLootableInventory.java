// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.loottable;

import java.util.UUID;
import org.bukkit.World;
import net.minecraft.world.level.Level;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public interface PaperLootableInventory extends PaperLootable, LootableInventory
{
    PaperLootableInventoryData lootableDataForAPI();
    
    Level getNMSWorld();
    
    default World getBukkitWorld() {
        return this.getNMSWorld().getWorld();
    }
    
    default boolean isRefillEnabled() {
        return this.getNMSWorld().paperConfig().lootables.autoReplenish;
    }
    
    default boolean hasBeenFilled() {
        return this.getLastFilled() != -1L;
    }
    
    default boolean hasPlayerLooted(final UUID player) {
        return this.lootableDataForAPI().hasPlayerLooted(player);
    }
    
    default boolean canPlayerLoot(final UUID player) {
        return this.lootableDataForAPI().canPlayerLoot(player, this.getNMSWorld().paperConfig());
    }
    
    default Long getLastLooted(final UUID player) {
        return this.lootableDataForAPI().getLastLooted(player);
    }
    
    default boolean setHasPlayerLooted(final UUID player, final boolean looted) {
        final boolean hasLooted = this.hasPlayerLooted(player);
        if (hasLooted != looted) {
            this.lootableDataForAPI().setPlayerLootedState(player, looted);
        }
        return hasLooted;
    }
    
    default boolean hasPendingRefill() {
        final long nextRefill = this.lootableDataForAPI().getNextRefill();
        return nextRefill != -1L && nextRefill > this.lootableDataForAPI().getLastFill();
    }
    
    default long getLastFilled() {
        return this.lootableDataForAPI().getLastFill();
    }
    
    default long getNextRefill() {
        return this.lootableDataForAPI().getNextRefill();
    }
    
    default long setNextRefill(long refillAt) {
        if (refillAt < -1L) {
            refillAt = -1L;
        }
        return this.lootableDataForAPI().setNextRefill(refillAt);
    }
}
