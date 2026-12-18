// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityExhaustionEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final ExhaustionReason exhaustionReason;
    private float exhaustion;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityExhaustionEvent(@NotNull final HumanEntity human, @NotNull final ExhaustionReason exhaustionReason, final float exhaustion) {
        super(human);
        this.exhaustionReason = exhaustionReason;
        this.exhaustion = exhaustion;
    }
    
    @NotNull
    @Override
    public HumanEntity getEntity() {
        return (HumanEntity)super.entity;
    }
    
    @NotNull
    public ExhaustionReason getExhaustionReason() {
        return this.exhaustionReason;
    }
    
    public float getExhaustion() {
        return this.exhaustion;
    }
    
    public void setExhaustion(final float exhaustion) {
        this.exhaustion = exhaustion;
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
        return EntityExhaustionEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityExhaustionEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum ExhaustionReason
    {
        BLOCK_MINED, 
        HUNGER_EFFECT, 
        DAMAGED, 
        ATTACK, 
        JUMP_SPRINT, 
        JUMP, 
        SWIM, 
        WALK_UNDERWATER, 
        WALK_ON_WATER, 
        SPRINT, 
        CROUCH, 
        WALK, 
        REGEN, 
        ENCHANTMENT_EFFECT, 
        UNKNOWN;
    }
}
