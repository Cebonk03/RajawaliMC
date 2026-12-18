// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityResurrectEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final EquipmentSlot hand;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityResurrectEvent(@NotNull final LivingEntity livingEntity, @Nullable final EquipmentSlot hand) {
        super(livingEntity);
        this.hand = hand;
    }
    
    @Deprecated(since = "1.19.2", forRemoval = true)
    @ApiStatus.Internal
    public EntityResurrectEvent(@NotNull final LivingEntity livingEntity) {
        this(livingEntity, null);
    }
    
    @NotNull
    @Override
    public LivingEntity getEntity() {
        return (LivingEntity)this.entity;
    }
    
    @Nullable
    public EquipmentSlot getHand() {
        return this.hand;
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
        return EntityResurrectEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityResurrectEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
