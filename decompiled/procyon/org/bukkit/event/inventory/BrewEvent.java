// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import java.util.List;
import org.bukkit.inventory.BrewerInventory;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockEvent;

public class BrewEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final BrewerInventory contents;
    private final List<ItemStack> results;
    private final int fuelLevel;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BrewEvent(@NotNull final Block brewer, @NotNull final BrewerInventory contents, @NotNull final List<ItemStack> results, final int fuelLevel) {
        super(brewer);
        this.contents = contents;
        this.results = results;
        this.fuelLevel = fuelLevel;
    }
    
    @NotNull
    public BrewerInventory getContents() {
        return this.contents;
    }
    
    @NotNull
    public List<ItemStack> getResults() {
        return this.results;
    }
    
    public int getFuelLevel() {
        return this.fuelLevel;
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
        return BrewEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BrewEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
