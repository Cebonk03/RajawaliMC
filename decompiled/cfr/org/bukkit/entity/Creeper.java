/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public interface Creeper
extends Monster {
    public boolean isPowered();

    public void setPowered(boolean var1);

    public void setMaxFuseTicks(int var1);

    public int getMaxFuseTicks();

    public void setFuseTicks(int var1);

    public int getFuseTicks();

    public void setExplosionRadius(int var1);

    public int getExplosionRadius();

    public void explode();

    public void ignite(@NotNull Entity var1);

    public void ignite();

    @Nullable
    public Entity getIgniter();

    public void setIgnited(boolean var1);

    public boolean isIgnited();
}

