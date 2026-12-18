// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerInteractEntityEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    protected Entity clickedEntity;
    private final EquipmentSlot hand;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerInteractEntityEvent(@NotNull final Player player, @NotNull final Entity clickedEntity) {
        this(player, clickedEntity, EquipmentSlot.HAND);
    }
    
    @ApiStatus.Internal
    public PlayerInteractEntityEvent(@NotNull final Player player, @NotNull final Entity clickedEntity, @NotNull final EquipmentSlot hand) {
        super(player);
        this.clickedEntity = clickedEntity;
        this.hand = hand;
    }
    
    @NotNull
    public Entity getRightClicked() {
        return this.clickedEntity;
    }
    
    @NotNull
    public EquipmentSlot getHand() {
        return this.hand;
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
        return PlayerInteractEntityEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerInteractEntityEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
