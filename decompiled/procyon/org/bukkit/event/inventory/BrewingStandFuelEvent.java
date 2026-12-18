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

public class BrewingStandFuelEvent extends BlockEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final ItemStack fuel;
    private int fuelPower;
    private boolean consuming;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public BrewingStandFuelEvent(@NotNull final Block brewingStand, @NotNull final ItemStack fuel, final int fuelPower) {
        super(brewingStand);
        this.consuming = true;
        this.fuel = fuel;
        this.fuelPower = fuelPower;
    }
    
    @NotNull
    public ItemStack getFuel() {
        return this.fuel;
    }
    
    public int getFuelPower() {
        return this.fuelPower;
    }
    
    public void setFuelPower(final int fuelPower) {
        this.fuelPower = fuelPower;
    }
    
    public boolean isConsuming() {
        return this.consuming;
    }
    
    public void setConsuming(final boolean consuming) {
        this.consuming = consuming;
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
        return BrewingStandFuelEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return BrewingStandFuelEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
