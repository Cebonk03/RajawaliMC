/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.event.entity;

import io.papermc.paper.event.entity.EntityKnockbackEvent;
import io.papermc.paper.event.entity.EntityPushedByEntityAttackEvent;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class EntityKnockbackByEntityEvent
extends EntityPushedByEntityAttackEvent {
    private final float knockbackStrength;
    private static transient /* synthetic */ String dUAJxPiyKH = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public EntityKnockbackByEntityEvent(LivingEntity entity, Entity hitBy, EntityKnockbackEvent.Cause cause, float knockbackStrength, Vector knockback) {
        super(entity, cause, hitBy, knockback);
        this.knockbackStrength = knockbackStrength;
    }

    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)super.getEntity();
    }

    @ApiStatus.Obsolete(since="1.20.6")
    public float getKnockbackStrength() {
        return this.knockbackStrength;
    }

    public Entity getHitBy() {
        return super.getPushedBy();
    }
}

