// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.NamespacedKey;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;

@NullMarked
public class PlayerRecipeDiscoverEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final NamespacedKey recipe;
    private boolean cancelled;
    private boolean showNotification;
    
    @ApiStatus.Internal
    public PlayerRecipeDiscoverEvent(final Player player, final NamespacedKey recipe, final boolean showNotification) {
        super(player);
        this.recipe = recipe;
        this.showNotification = showNotification;
    }
    
    public NamespacedKey getRecipe() {
        return this.recipe;
    }
    
    public boolean shouldShowNotification() {
        return this.showNotification;
    }
    
    public void shouldShowNotification(final boolean showNotification) {
        this.showNotification = showNotification;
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
        return PlayerRecipeDiscoverEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerRecipeDiscoverEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
