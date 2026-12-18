/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.Location;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Monster;
import org.jetbrains.annotations.Nullable;

public interface Vex
extends Monster {
    public boolean isCharging();

    public void setCharging(boolean var1);

    @Nullable
    public Location getBound();

    public void setBound(@Nullable Location var1);

    @Deprecated
    public int getLifeTicks();

    @Deprecated
    public void setLifeTicks(int var1);

    @Deprecated
    public boolean hasLimitedLife();

    @Nullable
    public Mob getSummoner();

    public void setSummoner(@Nullable Mob var1);

    public boolean hasLimitedLifetime();

    public void setLimitedLifetime(boolean var1);

    public int getLimitedLifetimeTicks();

    public void setLimitedLifetimeTicks(int var1);
}

