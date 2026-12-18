// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.bukkit.event.HandlerList;

public class PlayerInteractAtEntityEvent extends PlayerInteractEntityEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Vector position;
    
    @ApiStatus.Internal
    public PlayerInteractAtEntityEvent(@NotNull final Player player, @NotNull final Entity clickedEntity, @NotNull final Vector position) {
        this(player, clickedEntity, position, EquipmentSlot.HAND);
    }
    
    @ApiStatus.Internal
    public PlayerInteractAtEntityEvent(@NotNull final Player player, @NotNull final Entity clickedEntity, @NotNull final Vector position, @NotNull final EquipmentSlot hand) {
        super(player, clickedEntity, hand);
        this.position = position;
    }
    
    @NotNull
    public Vector getClickedPosition() {
        return this.position.clone();
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerInteractAtEntityEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerInteractAtEntityEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
