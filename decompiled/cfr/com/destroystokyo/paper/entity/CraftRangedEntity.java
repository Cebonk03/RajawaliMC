/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.entity;

import com.destroystokyo.paper.entity.RangedEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;

public interface CraftRangedEntity<T extends Mob>
extends RangedEntity {
    public T getHandle();

    @Override
    default public void rangedAttack(LivingEntity target, float charge) {
        ((RangedAttackMob)this.getHandle()).performRangedAttack(((CraftLivingEntity)target).getHandle(), charge);
    }

    @Override
    default public void setChargingAttack(boolean raiseHands) {
        ((Mob)this.getHandle()).setAggressive(raiseHands);
    }
}

