// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.entity;

import org.bukkit.entity.LivingEntity;
import org.jspecify.annotations.NullMarked;
import org.bukkit.entity.Mob;

@NullMarked
public interface RangedEntity extends Mob
{
    void rangedAttack(final LivingEntity p0, final float p1);
    
    @Deprecated(since = "1.19.2")
    void setChargingAttack(final boolean p0);
    
    @Deprecated(since = "1.19.2")
    default boolean isChargingAttack() {
        return this.isHandRaised();
    }
}
