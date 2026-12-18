// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerMapFilledEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack originalItem;
    private ItemStack createdMap;
    
    @ApiStatus.Internal
    public PlayerMapFilledEvent(final Player player, final ItemStack originalItem, final ItemStack createdMap) {
        super(player);
        this.originalItem = originalItem;
        this.createdMap = createdMap;
    }
    
    public ItemStack getOriginalItem() {
        return this.originalItem.clone();
    }
    
    public ItemStack getCreatedMap() {
        return this.createdMap.clone();
    }
    
    public void setCreatedMap(final ItemStack createdMap) {
        this.createdMap = createdMap.clone();
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerMapFilledEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerMapFilledEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
