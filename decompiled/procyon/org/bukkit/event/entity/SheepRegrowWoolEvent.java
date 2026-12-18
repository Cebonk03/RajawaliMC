// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Sheep;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class SheepRegrowWoolEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public SheepRegrowWoolEvent(@NotNull final Sheep sheep) {
        super(sheep);
    }
    
    @NotNull
    @Override
    public Sheep getEntity() {
        return (Sheep)this.entity;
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
        return SheepRegrowWoolEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return SheepRegrowWoolEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
