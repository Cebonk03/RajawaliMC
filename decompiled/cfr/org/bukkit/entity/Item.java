/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import io.papermc.paper.entity.Frictional;
import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Item
extends Entity,
Frictional {
    @NotNull
    public ItemStack getItemStack();

    public void setItemStack(@NotNull ItemStack var1);

    public int getPickupDelay();

    public void setPickupDelay(int var1);

    public void setUnlimitedLifetime(boolean var1);

    public boolean isUnlimitedLifetime();

    public void setOwner(@Nullable UUID var1);

    @Nullable
    public UUID getOwner();

    public void setThrower(@Nullable UUID var1);

    @Nullable
    public UUID getThrower();

    public boolean canMobPickup();

    public void setCanMobPickup(boolean var1);

    public boolean canPlayerPickup();

    public void setCanPlayerPickup(boolean var1);

    public boolean willAge();

    public void setWillAge(boolean var1);

    public int getHealth();

    public void setHealth(int var1);
}

