// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityTargetEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private Entity target;
    private final TargetReason reason;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityTargetEvent(@NotNull final Entity entity, @Nullable final Entity target, @NotNull final TargetReason reason) {
        super(entity);
        this.target = target;
        this.reason = reason;
    }
    
    @NotNull
    public TargetReason getReason() {
        return this.reason;
    }
    
    @Nullable
    public Entity getTarget() {
        return this.target;
    }
    
    public void setTarget(@Nullable final Entity target) {
        this.target = target;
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
        return EntityTargetEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityTargetEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum TargetReason
    {
        TARGET_DIED, 
        CLOSEST_PLAYER, 
        TARGET_ATTACKED_ENTITY, 
        @Deprecated(since = "1.13", forRemoval = true)
        PIG_ZOMBIE_TARGET, 
        FORGOT_TARGET, 
        TARGET_ATTACKED_OWNER, 
        OWNER_ATTACKED_TARGET, 
        RANDOM_TARGET, 
        DEFEND_VILLAGE, 
        TARGET_ATTACKED_NEARBY_ENTITY, 
        REINFORCEMENT_TARGET, 
        COLLISION, 
        CUSTOM, 
        CLOSEST_ENTITY, 
        FOLLOW_LEADER, 
        TEMPT, 
        TARGET_OTHER_LEVEL, 
        TARGET_INVALID, 
        UNKNOWN;
    }
}
