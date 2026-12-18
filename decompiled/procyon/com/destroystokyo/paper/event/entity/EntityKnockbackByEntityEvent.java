// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.util.Vector;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent;

@NullMarked
public class EntityKnockbackByEntityEvent extends EntityPushedByEntityAttackEvent
{
    private final float knockbackStrength;
    
    @ApiStatus.Internal
    public EntityKnockbackByEntityEvent(final LivingEntity entity, final Entity hitBy, final Cause cause, final float knockbackStrength, final Vector knockback) {
        super(entity, cause, hitBy, knockback);
        this.knockbackStrength = knockbackStrength;
    }
    
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)super.getEntity();
    }
    
    @ApiStatus.Obsolete(since = "1.20.6")
    public float getKnockbackStrength() {
        return this.knockbackStrength;
    }
    
    public Entity getHitBy() {
        return super.getPushedBy();
    }
}
