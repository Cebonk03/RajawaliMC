// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.entity.Player;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

public class PlayerLeashEntityEvent extends Event implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity leashHolder;
    private final Entity entity;
    private final Player player;
    private final EquipmentSlot hand;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerLeashEntityEvent(@NotNull final Entity entity, @NotNull final Entity leashHolder, @NotNull final Player leasher, @NotNull final EquipmentSlot hand) {
        this.leashHolder = leashHolder;
        this.entity = entity;
        this.player = leasher;
        this.hand = hand;
    }
    
    @Deprecated(since = "1.19.2", forRemoval = true)
    @ApiStatus.Internal
    public PlayerLeashEntityEvent(@NotNull final Entity entity, @NotNull final Entity leashHolder, @NotNull final Player leasher) {
        this(entity, leashHolder, leasher, EquipmentSlot.HAND);
    }
    
    @NotNull
    public Entity getLeashHolder() {
        return this.leashHolder;
    }
    
    @NotNull
    public Entity getEntity() {
        return this.entity;
    }
    
    @NotNull
    public final Player getPlayer() {
        return this.player;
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
        return PlayerLeashEntityEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerLeashEntityEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
