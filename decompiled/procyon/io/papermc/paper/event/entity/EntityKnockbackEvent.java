// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.util.Vector;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EntityKnockbackEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Cause cause;
    protected Vector knockback;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityKnockbackEvent(final Entity entity, final Cause cause, final Vector knockback) {
        super(entity);
        this.cause = cause;
        this.knockback = knockback;
    }
    
    public Cause getCause() {
        return this.cause;
    }
    
    public Vector getKnockback() {
        return this.knockback.clone();
    }
    
    public void setKnockback(final Vector knockback) {
        Preconditions.checkArgument(knockback != null, (Object)"knockback");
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
    
    @Override
    public HandlerList getHandlers() {
        return EntityKnockbackEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityKnockbackEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum Cause
    {
        DAMAGE, 
        ENTITY_ATTACK, 
        EXPLOSION, 
        SHIELD_BLOCK, 
        SWEEP_ATTACK, 
        PUSH, 
        UNKNOWN;
    }
}
