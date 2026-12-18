// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Slime;
import org.bukkit.entity.LivingEntity;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class SlimeTargetLivingEntityEvent extends SlimePathfindEvent
{
    private final LivingEntity target;
    
    @ApiStatus.Internal
    public SlimeTargetLivingEntityEvent(final Slime slime, final LivingEntity target) {
        super(slime);
        this.target = target;
    }
    
    public LivingEntity getTarget() {
        return this.target;
    }
}
