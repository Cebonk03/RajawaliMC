// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Projectile;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerLaunchProjectileEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Projectile projectile;
    private final ItemStack itemStack;
    private boolean consumeItem;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerLaunchProjectileEvent(final Player shooter, final ItemStack itemStack, final Projectile projectile) {
        super(shooter);
        this.consumeItem = true;
        this.itemStack = itemStack;
        this.projectile = projectile;
    }
    
    public Projectile getProjectile() {
        return this.projectile;
    }
    
    public ItemStack getItemStack() {
        return this.itemStack;
    }
    
    public boolean shouldConsume() {
        return this.consumeItem;
    }
    
    public void setShouldConsume(final boolean consumeItem) {
        this.consumeItem = consumeItem;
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
        return PlayerLaunchProjectileEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerLaunchProjectileEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
