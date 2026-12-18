/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.Location;
import org.bukkit.entity.AbstractVillager;
import org.jetbrains.annotations.Nullable;

public interface WanderingTrader
extends AbstractVillager {
    public int getDespawnDelay();

    public void setDespawnDelay(int var1);

    public void setCanDrinkPotion(boolean var1);

    public boolean canDrinkPotion();

    public void setCanDrinkMilk(boolean var1);

    public boolean canDrinkMilk();

    @Nullable
    public Location getWanderingTowards();

    public void setWanderingTowards(@Nullable Location var1);
}

