// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Entity;

@Deprecated(forRemoval = true)
public class EntityKnockbackByEntityEvent extends EntityKnockbackEvent
{
    private final Entity source;
    
    @ApiStatus.Internal
    public EntityKnockbackByEntityEvent(@NotNull final LivingEntity entity, @NotNull final Entity source, @NotNull final KnockbackCause cause, final double force, @NotNull final Vector rawKnockback, @NotNull final Vector knockback) {
        super(entity, cause, force, rawKnockback, knockback);
        this.source = source;
    }
    
    @NotNull
    public Entity getSourceEntity() {
        return this.source;
    }
}
