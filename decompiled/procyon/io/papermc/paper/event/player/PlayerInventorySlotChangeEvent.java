// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerInventorySlotChangeEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final int rawSlot;
    private final int slot;
    private final ItemStack oldItemStack;
    private final ItemStack newItemStack;
    private boolean triggerAdvancements;
    
    public PlayerInventorySlotChangeEvent(final Player player, final int rawSlot, final ItemStack oldItemStack, final ItemStack newItemStack) {
        super(player);
        this.triggerAdvancements = true;
        this.rawSlot = rawSlot;
        this.slot = player.getOpenInventory().convertSlot(rawSlot);
        this.oldItemStack = oldItemStack;
        this.newItemStack = newItemStack;
    }
    
    public int getRawSlot() {
        return this.rawSlot;
    }
    
    public int getSlot() {
        return this.slot;
    }
    
    public ItemStack getOldItemStack() {
        return this.oldItemStack;
    }
    
    public ItemStack getNewItemStack() {
        return this.newItemStack;
    }
    
    public boolean shouldTriggerAdvancements() {
        return this.triggerAdvancements;
    }
    
    public void setShouldTriggerAdvancements(final boolean triggerAdvancements) {
        this.triggerAdvancements = triggerAdvancements;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerInventorySlotChangeEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerInventorySlotChangeEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
