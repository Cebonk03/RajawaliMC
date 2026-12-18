// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerShieldDisableEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity damager;
    private int cooldown;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerShieldDisableEvent(final Player player, final Entity damager, final int cooldown) {
        super(player);
        this.damager = damager;
        this.cooldown = cooldown;
    }
    
    public Entity getDamager() {
        return this.damager;
    }
    
    public int getCooldown() {
        return this.cooldown;
    }
    
    public void setCooldown(final int cooldown) {
        Preconditions.checkArgument(cooldown >= 0, (Object)"The cooldown has to be equal to or greater than 0!");
        this.cooldown = cooldown;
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
        return PlayerShieldDisableEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerShieldDisableEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
