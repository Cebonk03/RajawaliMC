/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.spawner;

import org.bukkit.inventory.ItemStack;
import org.bukkit.spawner.BaseSpawner;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface Spawner
extends BaseSpawner {
    @Override
    public void setDelay(int var1);

    public int getMinSpawnDelay();

    public void setMinSpawnDelay(int var1);

    public int getMaxSpawnDelay();

    public void setMaxSpawnDelay(int var1);

    public int getSpawnCount();

    public void setSpawnCount(int var1);

    public int getMaxNearbyEntities();

    public void setMaxNearbyEntities(int var1);

    public boolean isActivated();

    public void resetTimer();

    public void setSpawnedItem(ItemStack var1);
}

