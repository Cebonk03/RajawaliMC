/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.entity;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.entity.EntityKnockbackEvent;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@Deprecated(forRemoval=true)
public class EntityKnockbackByEntityEvent
extends EntityKnockbackEvent {
    private final Entity source;
    private static transient /* synthetic */ String eDleZhrqEj = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public EntityKnockbackByEntityEvent(@NotNull LivingEntity entity, @NotNull Entity source, @NotNull EntityKnockbackEvent.KnockbackCause cause, double force, @NotNull Vector rawKnockback, @NotNull Vector knockback) {
        super(entity, cause, force, rawKnockback, knockback);
        this.source = source;
    }

    @NotNull
    public Entity getSourceEntity() {
        return this.source;
    }
}

