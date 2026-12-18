// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Warden;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class WardenAngerChangeEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity target;
    private final int oldAnger;
    private int newAnger;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public WardenAngerChangeEvent(final Warden warden, final Entity target, final int oldAnger, final int newAnger) {
        super(warden);
        this.target = target;
        this.oldAnger = oldAnger;
        this.newAnger = newAnger;
    }
    
    public Entity getTarget() {
        return this.target;
    }
    
    public int getOldAnger() {
        return this.oldAnger;
    }
    
    public int getNewAnger() {
        return this.newAnger;
    }
    
    public void setNewAnger(final int newAnger) {
        Preconditions.checkArgument(newAnger <= 150, (Object)"newAnger must not be greater than 150");
        this.newAnger = newAnger;
    }
    
    @Override
    public Warden getEntity() {
        return (Warden)super.getEntity();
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
        return WardenAngerChangeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return WardenAngerChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
