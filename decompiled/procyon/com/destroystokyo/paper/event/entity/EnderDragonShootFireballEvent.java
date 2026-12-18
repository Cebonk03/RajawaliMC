// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EnderDragon;
import org.bukkit.entity.DragonFireball;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EnderDragonShootFireballEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final DragonFireball fireball;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EnderDragonShootFireballEvent(final EnderDragon entity, final DragonFireball fireball) {
        super(entity);
        this.fireball = fireball;
    }
    
    @Override
    public EnderDragon getEntity() {
        return (EnderDragon)super.getEntity();
    }
    
    public DragonFireball getFireball() {
        return this.fireball;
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
        return EnderDragonShootFireballEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EnderDragonShootFireballEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
