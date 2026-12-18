// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Animals;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class EntityEnterLoveModeEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final HumanEntity humanEntity;
    private int ticksInLove;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityEnterLoveModeEvent(@NotNull final Animals animalInLove, @Nullable final HumanEntity humanEntity, final int ticksInLove) {
        super(animalInLove);
        this.humanEntity = humanEntity;
        this.ticksInLove = ticksInLove;
    }
    
    @NotNull
    @Override
    public Animals getEntity() {
        return (Animals)this.entity;
    }
    
    @Nullable
    public HumanEntity getHumanEntity() {
        return this.humanEntity;
    }
    
    public int getTicksInLove() {
        return this.ticksInLove;
    }
    
    public void setTicksInLove(final int ticksInLove) {
        this.ticksInLove = ticksInLove;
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
        return EntityEnterLoveModeEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return EntityEnterLoveModeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
