// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class PlayerSwapHandItemsEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private ItemStack mainHandItem;
    private ItemStack offHandItem;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerSwapHandItemsEvent(@NotNull final Player player, @NotNull final ItemStack mainHandItem, @NotNull final ItemStack offHandItem) {
        super(player);
        this.mainHandItem = mainHandItem;
        this.offHandItem = offHandItem;
    }
    
    @NotNull
    public ItemStack getMainHandItem() {
        return this.mainHandItem;
    }
    
    public void setMainHandItem(@Nullable final ItemStack mainHandItem) {
        this.mainHandItem = ((mainHandItem == null) ? ItemStack.empty() : mainHandItem);
    }
    
    @NotNull
    public ItemStack getOffHandItem() {
        return this.offHandItem;
    }
    
    public void setOffHandItem(@Nullable final ItemStack offHandItem) {
        this.offHandItem = ((offHandItem == null) ? ItemStack.empty() : offHandItem);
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
        return PlayerSwapHandItemsEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerSwapHandItemsEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
