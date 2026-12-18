// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.bukkit.block.Block;
import org.jetbrains.annotations.NotNull;
import org.bukkit.inventory.ItemStack;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

public class BlockDamageAbortEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Player player;
    private final ItemStack itemstack;
    
    public BlockDamageAbortEvent(@NotNull final Player player, @NotNull final Block block, @NotNull final ItemStack itemInHand) {
        super(block);
        this.player = player;
        this.itemstack = itemInHand;
    }
    
    @NotNull
    public Player getPlayer() {
        return this.player;
    }
    
    @NotNull
    public ItemStack getItemInHand() {
        return this.itemstack;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return BlockDamageAbortEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BlockDamageAbortEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
