/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Animals;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public interface Goat
extends Animals {
    public boolean hasLeftHorn();

    public void setLeftHorn(boolean var1);

    public boolean hasRightHorn();

    public void setRightHorn(boolean var1);

    public boolean isScreaming();

    public void setScreaming(boolean var1);

    public void ram(@NotNull LivingEntity var1);
}

