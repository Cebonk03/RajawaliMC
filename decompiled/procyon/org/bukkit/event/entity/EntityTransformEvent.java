// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import java.util.Collections;
import org.bukkit.entity.Entity;
import java.util.List;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;

@NullMarked
public class EntityTransformEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final List<Entity> convertedList;
    private final Entity converted;
    private final TransformReason transformReason;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityTransformEvent(final Entity original, final List<Entity> convertedList, final TransformReason transformReason) {
        super(original);
        this.convertedList = Collections.unmodifiableList((List<? extends Entity>)convertedList);
        this.converted = convertedList.getFirst();
        this.transformReason = transformReason;
    }
    
    public List<Entity> getTransformedEntities() {
        return this.convertedList;
    }
    
    public Entity getTransformedEntity() {
        return this.converted;
    }
    
    public TransformReason getTransformReason() {
        return this.transformReason;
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
        return EntityTransformEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityTransformEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum TransformReason
    {
        CURED, 
        FROZEN, 
        INFECTION, 
        DROWNED, 
        SHEARED, 
        LIGHTNING, 
        SPLIT, 
        PIGLIN_ZOMBIFIED, 
        METAMORPHOSIS, 
        UNKNOWN;
    }
}
