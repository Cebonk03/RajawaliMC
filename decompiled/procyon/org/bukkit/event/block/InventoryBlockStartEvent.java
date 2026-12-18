// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.block;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;

public class InventoryBlockStartEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    protected ItemStack source;
    
    @ApiStatus.Internal
    public InventoryBlockStartEvent(@NotNull final Block block, @NotNull final ItemStack source) {
        super(block);
        this.source = source;
    }
    
    @NotNull
    public ItemStack getSource() {
        return this.source;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return InventoryBlockStartEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return InventoryBlockStartEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
