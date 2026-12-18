/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.entity;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface RangedEntity
extends Mob {
    public void rangedAttack(LivingEntity var1, float var2);

    @Deprecated(since="1.19.2")
    public void setChargingAttack(boolean var1);

    @Deprecated(since="1.19.2")
    default public boolean isChargingAttack() {
        return this.isHandRaised();
    }
}

