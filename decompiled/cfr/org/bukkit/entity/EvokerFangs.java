/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.entity;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public interface EvokerFangs
extends Entity {
    @Nullable
    public LivingEntity getOwner();

    public void setOwner(@Nullable LivingEntity var1);

    public int getAttackDelay();

    public void setAttackDelay(int var1);
}

