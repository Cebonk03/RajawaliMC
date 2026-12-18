// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.NamespacedKey;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerItemGroupCooldownEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final NamespacedKey cooldownGroup;
    private int cooldown;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerItemGroupCooldownEvent(final Player player, final NamespacedKey cooldownGroup, final int cooldown) {
        super(player);
        this.cooldownGroup = cooldownGroup;
        this.cooldown = cooldown;
    }
    
    public NamespacedKey getCooldownGroup() {
        return this.cooldownGroup;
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
        return PlayerItemGroupCooldownEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerItemGroupCooldownEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
