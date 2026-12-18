// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerBucketEntityEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    protected final Entity entity;
    private final ItemStack originalBucket;
    private final ItemStack entityBucket;
    private final EquipmentSlot hand;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerBucketEntityEvent(@NotNull final Player player, @NotNull final Entity entity, @NotNull final ItemStack originalBucket, @NotNull final ItemStack entityBucket, @NotNull final EquipmentSlot hand) {
        super(player);
        this.entity = entity;
        this.originalBucket = originalBucket;
        this.entityBucket = entityBucket;
        this.hand = hand;
    }
    
    @NotNull
    public Entity getEntity() {
        return this.entity;
    }
    
    @NotNull
    public ItemStack getOriginalBucket() {
        return this.originalBucket;
    }
    
    @NotNull
    public ItemStack getEntityBucket() {
        return this.entityBucket;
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
        return PlayerBucketEntityEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerBucketEntityEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
