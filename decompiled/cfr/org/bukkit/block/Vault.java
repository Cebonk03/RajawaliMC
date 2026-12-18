/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.block;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;
import org.bukkit.block.TileState;
import org.bukkit.inventory.ItemStack;
import org.bukkit.loot.LootTable;
import org.jetbrains.annotations.Unmodifiable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface Vault
extends TileState {
    public double getActivationRange();

    public void setActivationRange(double var1);

    public double getDeactivationRange();

    public void setDeactivationRange(double var1);

    public ItemStack getKeyItem();

    public void setKeyItem(ItemStack var1);

    public LootTable getLootTable();

    public void setLootTable(LootTable var1);

    public @Nullable LootTable getDisplayedLootTable();

    public void setDisplayedLootTable(@Nullable LootTable var1);

    public long getNextStateUpdateTime();

    public void setNextStateUpdateTime(long var1);

    public @Unmodifiable Collection<UUID> getRewardedPlayers();

    public boolean addRewardedPlayer(UUID var1);

    public boolean removeRewardedPlayer(UUID var1);

    public boolean hasRewardedPlayer(UUID var1);

    public @Unmodifiable Set<UUID> getConnectedPlayers();

    public boolean hasConnectedPlayer(UUID var1);

    public ItemStack getDisplayedItem();

    public void setDisplayedItem(ItemStack var1);
}

