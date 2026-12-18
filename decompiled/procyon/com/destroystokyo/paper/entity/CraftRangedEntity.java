// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.entity;

import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.Mob;

public interface CraftRangedEntity<T extends net.minecraft.world.entity.Mob & RangedAttackMob> extends RangedEntity
{
    T getHandle();
    
    default void rangedAttack(final LivingEntity target, final float charge) {
        this.getHandle().performRangedAttack(((CraftLivingEntity)target).getHandle(), charge);
    }
    
    default void setChargingAttack(final boolean raiseHands) {
        this.getHandle().setAggressive(raiseHands);
    }
}
