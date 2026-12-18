// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Pose;
import org.bukkit.event.HandlerList;

public class EntityPoseChangeEvent extends EntityEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Pose pose;
    
    @ApiStatus.Internal
    public EntityPoseChangeEvent(@NotNull final Entity entity, @NotNull final Pose pose) {
        super(entity);
        this.pose = pose;
    }
    
    @NotNull
    public Pose getPose() {
        return this.pose;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return EntityPoseChangeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityPoseChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
