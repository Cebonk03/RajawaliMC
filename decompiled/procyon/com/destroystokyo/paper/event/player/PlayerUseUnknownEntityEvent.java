// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerUseUnknownEntityEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final int entityId;
    private final boolean attack;
    private final EquipmentSlot hand;
    private final Vector clickedPosition;
    
    @ApiStatus.Internal
    public PlayerUseUnknownEntityEvent(final Player player, final int entityId, final boolean attack, final EquipmentSlot hand, final Vector clickedPosition) {
        super(player);
        this.entityId = entityId;
        this.attack = attack;
        this.hand = hand;
        this.clickedPosition = clickedPosition;
    }
    
    public int getEntityId() {
        return this.entityId;
    }
    
    public boolean isAttack() {
        return this.attack;
    }
    
    public EquipmentSlot getHand() {
        return this.hand;
    }
    
    public Vector getClickedRelativePosition() {
        return (this.clickedPosition != null) ? this.clickedPosition.clone() : null;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerUseUnknownEntityEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerUseUnknownEntityEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
