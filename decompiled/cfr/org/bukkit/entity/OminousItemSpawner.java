/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface OminousItemSpawner
extends Entity {
    @NotNull
    public ItemStack getItem();

    public void setItem(@Nullable ItemStack var1);

    public long getSpawnItemAfterTicks();

    public void setSpawnItemAfterTicks(long var1);
}

