// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.block.Block;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Cancellable;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public class PlayerFlowerPotManipulateEvent extends PlayerEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Block flowerpot;
    private final ItemStack item;
    private final boolean placing;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public PlayerFlowerPotManipulateEvent(final Player player, final Block flowerpot, final ItemStack item, final boolean placing) {
        super(player);
        this.flowerpot = flowerpot;
        this.item = item;
        this.placing = placing;
    }
    
    public Block getFlowerpot() {
        return this.flowerpot;
    }
    
    public ItemStack getItem() {
        return this.item;
    }
    
    public boolean isPlacing() {
        return this.placing;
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
        return PlayerFlowerPotManipulateEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerFlowerPotManipulateEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
