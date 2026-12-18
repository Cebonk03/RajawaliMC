/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.Location;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.WaterMob;
import org.jetbrains.annotations.Nullable;

public interface Dolphin
extends Ageable,
WaterMob {
    public int getMoistness();

    public void setMoistness(int var1);

    public void setHasFish(boolean var1);

    public boolean hasFish();

    @Nullable
    public Location getTreasureLocation();

    public void setTreasureLocation(@Nullable Location var1);
}

