// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Tameable;
import net.kyori.adventure.text.Component;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class TameableDeathMessageEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private Component deathMessage;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public TameableDeathMessageEvent(final Tameable tameable, final Component deathMessage) {
        super(tameable);
        this.deathMessage = deathMessage;
    }
    
    public void deathMessage(final Component deathMessage) {
        this.deathMessage = deathMessage;
    }
    
    public Component deathMessage() {
        return this.deathMessage;
    }
    
    @Override
    public Tameable getEntity() {
        return (Tameable)super.getEntity();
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
        return TameableDeathMessageEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return TameableDeathMessageEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
