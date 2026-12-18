// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.LivingEntity;
import java.util.List;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class AreaEffectCloudApplyEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final List<LivingEntity> affectedEntities;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public AreaEffectCloudApplyEvent(@NotNull final AreaEffectCloud entity, @NotNull final List<LivingEntity> affectedEntities) {
        super(entity);
        this.affectedEntities = affectedEntities;
    }
    
    @NotNull
    @Override
    public AreaEffectCloud getEntity() {
        return (AreaEffectCloud)this.entity;
    }
    
    @NotNull
    public List<LivingEntity> getAffectedEntities() {
        return this.affectedEntities;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return AreaEffectCloudApplyEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return AreaEffectCloudApplyEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
