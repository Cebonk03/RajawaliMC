/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.event.entity;

import io.papermc.paper.event.entity.EntityKnockbackEvent;
import org.bukkit.entity.Entity;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class EntityPushedByEntityAttackEvent
extends EntityKnockbackEvent {
    private final Entity pushedBy;
    private static transient /* synthetic */ String kamOkHcWDh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public EntityPushedByEntityAttackEvent(Entity entity, EntityKnockbackEvent.Cause cause, Entity pushedBy, Vector knockback) {
        super(entity, cause, knockback);
        this.pushedBy = pushedBy;
    }

    public Entity getPushedBy() {
        return this.pushedBy;
    }

    @Deprecated(since="1.20.6", forRemoval=true)
    public Vector getAcceleration() {
        return this.knockback;
    }

    @Deprecated(since="1.20.6", forRemoval=true)
    public void setAcceleration(Vector acceleration) {
        super.setKnockback(acceleration);
    }
}

