// 
// Decompiled by Procyon v0.6.0
// 

package org.dreeam.leaf.event.player;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.Map;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerInventoryOverflowEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Inventory inventory;
    private final Map<Integer, ItemStack> overflowItemStacks;
    
    public PlayerInventoryOverflowEvent(final Player player, final Map<Integer, ItemStack> overflowItemStacks) {
        super(player);
        this.inventory = player.getInventory();
        this.overflowItemStacks = overflowItemStacks;
    }
    
    public Inventory getPlayerInventory() {
        return this.inventory;
    }
    
    public Map<Integer, ItemStack> getOverflowItemStacks() {
        return this.overflowItemStacks;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerInventoryOverflowEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerInventoryOverflowEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
