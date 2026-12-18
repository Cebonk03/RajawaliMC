// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.bukkit.block.Block;
import org.bukkit.inventory.Inventory;
import org.bukkit.event.HandlerList;
import org.bukkit.event.block.BlockEvent;

public class HopperInventorySearchEvent extends BlockEvent
{
    private static final HandlerList HANDLER_LIST;
    private Inventory inventory;
    private final ContainerType containerType;
    private final Block searchBlock;
    
    @ApiStatus.Internal
    public HopperInventorySearchEvent(@Nullable final Inventory inventory, @NotNull final ContainerType containerType, @NotNull final Block hopper, @NotNull final Block searchBlock) {
        super(hopper);
        this.inventory = inventory;
        this.containerType = containerType;
        this.searchBlock = searchBlock;
    }
    
    public void setInventory(@Nullable final Inventory inventory) {
        this.inventory = inventory;
    }
    
    @Nullable
    public Inventory getInventory() {
        return this.inventory;
    }
    
    @NotNull
    public ContainerType getContainerType() {
        return this.containerType;
    }
    
    @NotNull
    public Block getSearchBlock() {
        return this.searchBlock;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return HopperInventorySearchEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return HopperInventorySearchEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum ContainerType
    {
        SOURCE, 
        DESTINATION;
    }
}
