// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.NamespacedKey;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerRecipeBookClickEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private NamespacedKey recipe;
    private boolean makeAll;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerRecipeBookClickEvent(final Player player, final NamespacedKey recipe, final boolean makeAll) {
        super(player);
        this.recipe = recipe;
        this.makeAll = makeAll;
    }
    
    public NamespacedKey getRecipe() {
        return this.recipe;
    }
    
    public void setRecipe(final NamespacedKey recipe) {
        this.recipe = recipe;
    }
    
    public boolean isMakeAll() {
        return this.makeAll;
    }
    
    public void setMakeAll(final boolean makeAll) {
        this.makeAll = makeAll;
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
        return PlayerRecipeBookClickEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerRecipeBookClickEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
