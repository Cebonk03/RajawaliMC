// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;

public class PlayerShowEntityEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Entity entity;
    
    @ApiStatus.Internal
    public PlayerShowEntityEvent(@NotNull final Player player, @NotNull final Entity entity) {
        super(player);
        this.entity = entity;
    }
    
    @NotNull
    public Entity getEntity() {
        return this.entity;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerShowEntityEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerShowEntityEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
