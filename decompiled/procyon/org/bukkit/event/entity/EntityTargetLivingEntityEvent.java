// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.bukkit.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;

public class EntityTargetLivingEntityEvent extends EntityTargetEvent
{
    @ApiStatus.Internal
    public EntityTargetLivingEntityEvent(@NotNull final Entity entity, @Nullable final LivingEntity target, @NotNull final TargetReason reason) {
        super(entity, target, reason);
    }
    
    @Nullable
    @Override
    public LivingEntity getTarget() {
        return (LivingEntity)super.getTarget();
    }
    
    @Override
    public void setTarget(@Nullable final Entity target) {
        if (target == null || target instanceof LivingEntity) {
            super.setTarget(target);
        }
    }
}
