// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;

public class PlayerItemBreakEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack brokenItem;
    
    @ApiStatus.Internal
    public PlayerItemBreakEvent(@NotNull final Player player, @NotNull final ItemStack brokenItem) {
        super(player);
        this.brokenItem = brokenItem;
    }
    
    @NotNull
    public ItemStack getBrokenItem() {
        return this.brokenItem;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerItemBreakEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerItemBreakEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
