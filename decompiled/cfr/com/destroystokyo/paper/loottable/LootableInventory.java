/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.loottable;

import java.util.UUID;
import org.bukkit.entity.Player;
import org.bukkit.loot.Lootable;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public interface LootableInventory
extends Lootable {
    public boolean isRefillEnabled();

    public boolean hasBeenFilled();

    default public boolean hasPlayerLooted(Player player) {
        return this.hasPlayerLooted(player.getUniqueId());
    }

    public boolean canPlayerLoot(UUID var1);

    public boolean hasPlayerLooted(UUID var1);

    default public @Nullable Long getLastLooted(Player player) {
        return this.getLastLooted(player.getUniqueId());
    }

    public @Nullable Long getLastLooted(UUID var1);

    default public boolean setHasPlayerLooted(Player player, boolean looted) {
        return this.setHasPlayerLooted(player.getUniqueId(), looted);
    }

    public boolean setHasPlayerLooted(UUID var1, boolean var2);

    public boolean hasPendingRefill();

    public long getLastFilled();

    public long getNextRefill();

    public long setNextRefill(long var1);
}

