/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Flying;
import org.jetbrains.annotations.Nullable;

public interface Phantom
extends Flying,
Enemy {
    public int getSize();

    public void setSize(int var1);

    @Nullable
    public UUID getSpawningEntity();

    public boolean shouldBurnInDay();

    public void setShouldBurnInDay(boolean var1);

    @Nullable
    public Location getAnchorLocation();

    public void setAnchorLocation(@Nullable Location var1);
}

