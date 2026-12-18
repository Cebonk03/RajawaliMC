// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.loottable;

import java.util.UUID;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NullMarked;
import org.bukkit.loot.Lootable;

@NullMarked
public interface LootableInventory extends Lootable
{
    boolean isRefillEnabled();
    
    boolean hasBeenFilled();
    
    default boolean hasPlayerLooted(final Player player) {
        return this.hasPlayerLooted(player.getUniqueId());
    }
    
    boolean canPlayerLoot(final UUID p0);
    
    boolean hasPlayerLooted(final UUID p0);
    
    default Long getLastLooted(final Player player) {
        return this.getLastLooted(player.getUniqueId());
    }
    
    Long getLastLooted(final UUID p0);
    
    default boolean setHasPlayerLooted(final Player player, final boolean looted) {
        return this.setHasPlayerLooted(player.getUniqueId(), looted);
    }
    
    boolean setHasPlayerLooted(final UUID p0, final boolean p1);
    
    boolean hasPendingRefill();
    
    long getLastFilled();
    
    long getNextRefill();
    
    long setNextRefill(final long p0);
}
