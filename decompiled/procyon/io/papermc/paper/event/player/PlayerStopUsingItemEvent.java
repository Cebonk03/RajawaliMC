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
public class PlayerStopUsingItemEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack item;
    private final int ticksHeldFor;
    
    public PlayerStopUsingItemEvent(final Player player, final ItemStack item, final int ticksHeldFor) {
        super(player);
        this.item = item;
        this.ticksHeldFor = ticksHeldFor;
    }
    
    public ItemStack getItem() {
        return this.item;
    }
    
    public int getTicksHeldFor() {
        return this.ticksHeldFor;
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerStopUsingItemEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerStopUsingItemEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
