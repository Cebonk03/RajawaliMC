// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.inventory;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
public class ItemCraftedEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private final ItemStack craftedItem;
    
    @ApiStatus.Internal
    public ItemCraftedEvent(final Player player, final ItemStack craftedItem) {
        this.player = player;
        this.craftedItem = craftedItem;
    }
    
    public Player getPlayer() {
        return this.player;
    }
    
    public ItemStack getCraftedItem() {
        return this.craftedItem.clone();
    }
    
    @Override
    public HandlerList getHandlers() {
        return ItemCraftedEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return ItemCraftedEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
