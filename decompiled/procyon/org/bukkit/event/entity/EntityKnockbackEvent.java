// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

@Deprecated(forRemoval = true)
public class EntityKnockbackEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final KnockbackCause cause;
    private final double force;
    private final Vector rawKnockback;
    private Vector knockback;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityKnockbackEvent(@NotNull final LivingEntity entity, @NotNull final KnockbackCause cause, final double force, @NotNull final Vector rawKnockback, @NotNull final Vector knockback) {
        super(entity);
        this.cause = cause;
        this.force = force;
        this.rawKnockback = rawKnockback;
        this.knockback = knockback;
    }
    
    @NotNull
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)this.entity;
    }
    
    @NotNull
    public KnockbackCause getCause() {
        return this.cause;
    }
    
    public double getForce() {
        return this.force;
    }
    
    @NotNull
    public Vector getKnockback() {
        return this.rawKnockback.clone();
    }
    
    @NotNull
    public Vector getFinalKnockback() {
        return this.knockback.clone();
    }
    
    @NotNull
    public void setFinalKnockback(@NotNull final Vector knockback) {
        Preconditions.checkArgument(knockback != null, (Object)"Knockback cannot be null");
        this.knockback = knockback.clone();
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
        return EntityKnockbackEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityKnockbackEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum KnockbackCause
    {
        DAMAGE, 
        ENTITY_ATTACK, 
        EXPLOSION, 
        SHIELD_BLOCK, 
        SWEEP_ATTACK, 
        UNKNOWN;
    }
}
