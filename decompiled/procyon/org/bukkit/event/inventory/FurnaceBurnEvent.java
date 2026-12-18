// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.inventory;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;
import org.bukkit.event.block.BlockEvent;

public class FurnaceBurnEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack fuel;
    private int burnTime;
    private boolean burning;
    private boolean consumeFuel;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public FurnaceBurnEvent(@NotNull final Block furnace, @NotNull final ItemStack fuel, final int burnTime) {
        super(furnace);
        this.burning = true;
        this.consumeFuel = true;
        this.fuel = fuel;
        this.burnTime = burnTime;
    }
    
    @NotNull
    public ItemStack getFuel() {
        return this.fuel;
    }
    
    public int getBurnTime() {
        return this.burnTime;
    }
    
    public void setBurnTime(final int burnTime) {
        this.burnTime = Math.clamp(burnTime, -32768, 32767);
    }
    
    public boolean isBurning() {
        return this.burning;
    }
    
    public void setBurning(final boolean burning) {
        this.burning = burning;
    }
    
    public boolean willConsumeFuel() {
        return this.consumeFuel;
    }
    
    public void setConsumeFuel(final boolean consumeFuel) {
        this.consumeFuel = consumeFuel;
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
        return FurnaceBurnEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return FurnaceBurnEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
