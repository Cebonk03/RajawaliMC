// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.EnderDragon;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EnderDragonChangePhaseEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final EnderDragon.Phase currentPhase;
    private EnderDragon.Phase newPhase;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EnderDragonChangePhaseEvent(@NotNull final EnderDragon enderDragon, @Nullable final EnderDragon.Phase currentPhase, @NotNull final EnderDragon.Phase newPhase) {
        super(enderDragon);
        this.currentPhase = currentPhase;
        this.newPhase = newPhase;
    }
    
    @NotNull
    @Override
    public EnderDragon getEntity() {
        return (EnderDragon)this.entity;
    }
    
    @Nullable
    public EnderDragon.Phase getCurrentPhase() {
        return this.currentPhase;
    }
    
    @NotNull
    public EnderDragon.Phase getNewPhase() {
        return this.newPhase;
    }
    
    public void setNewPhase(@NotNull final EnderDragon.Phase newPhase) {
        Preconditions.checkArgument(newPhase != null, (Object)"New dragon phase cannot be null");
        this.newPhase = newPhase;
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
        return EnderDragonChangePhaseEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EnderDragonChangePhaseEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
