// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.DragonFireball;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.LivingEntity;
import java.util.Collection;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EnderDragonFireballHitEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Collection<LivingEntity> targets;
    private final AreaEffectCloud areaEffectCloud;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EnderDragonFireballHitEvent(final DragonFireball fireball, final Collection<LivingEntity> targets, final AreaEffectCloud areaEffectCloud) {
        super(fireball);
        this.targets = targets;
        this.areaEffectCloud = areaEffectCloud;
    }
    
    @Override
    public DragonFireball getEntity() {
        return (DragonFireball)super.getEntity();
    }
    
    public Collection<LivingEntity> getTargets() {
        return this.targets;
    }
    
    public AreaEffectCloud getAreaEffectCloud() {
        return this.areaEffectCloud;
    }
    
    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
    
    @Override
    public void setCancelled(final boolean cancel) {
        this.cancelled = cancel;
    }
    
    @Override
    public HandlerList getHandlers() {
        return EnderDragonFireballHitEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EnderDragonFireballHitEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
