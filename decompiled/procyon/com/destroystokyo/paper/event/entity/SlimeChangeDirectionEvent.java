// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Slime;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class SlimeChangeDirectionEvent extends SlimePathfindEvent
{
    private float yaw;
    
    @ApiStatus.Internal
    public SlimeChangeDirectionEvent(final Slime slime, final float yaw) {
        super(slime);
        this.yaw = yaw;
    }
    
    public float getNewYaw() {
        return this.yaw;
    }
    
    public void setNewYaw(final float yaw) {
        this.yaw = yaw;
    }
}
