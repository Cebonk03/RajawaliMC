// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerNameEntityEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private LivingEntity entity;
    private Component name;
    private boolean persistent;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerNameEntityEvent(final Player player, final LivingEntity entity, final Component name, final boolean persistent) {
        super(player);
        this.entity = entity;
        this.name = name;
        this.persistent = persistent;
    }
    
    public Component getName() {
        return this.name;
    }
    
    public void setName(final Component name) {
        this.name = name;
    }
    
    public LivingEntity getEntity() {
        return this.entity;
    }
    
    public void setEntity(final LivingEntity entity) {
        this.entity = entity;
    }
    
    public boolean isPersistent() {
        return this.persistent;
    }
    
    public void setPersistent(final boolean persistent) {
        this.persistent = persistent;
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
        return PlayerNameEntityEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerNameEntityEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
