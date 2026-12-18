// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Entity;
import org.bukkit.DyeColor;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.entity.EntityEvent;

@NullMarked
public class EntityDyeEvent extends EntityEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private DyeColor dyeColor;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public EntityDyeEvent(final Entity entity, final DyeColor dyeColor, final Player player) {
        super(entity);
        this.dyeColor = dyeColor;
        this.player = player;
    }
    
    public DyeColor getColor() {
        return this.dyeColor;
    }
    
    public void setColor(final DyeColor dyeColor) {
        this.dyeColor = dyeColor;
    }
    
    public Player getPlayer() {
        return this.player;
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
        return EntityDyeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return EntityDyeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
