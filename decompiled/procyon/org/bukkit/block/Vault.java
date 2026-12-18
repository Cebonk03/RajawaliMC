// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.block;

import java.util.Set;
import java.util.UUID;
import java.util.Collection;
import org.bukkit.loot.LootTable;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Vault extends TileState
{
    double getActivationRange();
    
    void setActivationRange(final double p0);
    
    double getDeactivationRange();
    
    void setDeactivationRange(final double p0);
    
    ItemStack getKeyItem();
    
    void setKeyItem(final ItemStack p0);
    
    LootTable getLootTable();
    
    void setLootTable(final LootTable p0);
    
    LootTable getDisplayedLootTable();
    
    void setDisplayedLootTable(final LootTable p0);
    
    long getNextStateUpdateTime();
    
    void setNextStateUpdateTime(final long p0);
    
    Collection<UUID> getRewardedPlayers();
    
    boolean addRewardedPlayer(final UUID p0);
    
    boolean removeRewardedPlayer(final UUID p0);
    
    boolean hasRewardedPlayer(final UUID p0);
    
    Set<UUID> getConnectedPlayers();
    
    boolean hasConnectedPlayer(final UUID p0);
    
    ItemStack getDisplayedItem();
    
    void setDisplayedItem(final ItemStack p0);
}
