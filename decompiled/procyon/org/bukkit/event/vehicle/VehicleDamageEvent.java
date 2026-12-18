// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.vehicle;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Vehicle;
import org.bukkit.entity.Entity;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Cancellable;

public class VehicleDamageEvent extends VehicleEvent implements Cancellable
{
    private static final HandlerList HANDLER_LIST;
    private final Entity attacker;
    private double damage;
    private boolean cancelled;
    
    @ApiStatus.Internal
    public VehicleDamageEvent(@NotNull final Vehicle vehicle, @Nullable final Entity attacker, final double damage) {
        super(vehicle);
        this.attacker = attacker;
        this.damage = damage;
    }
    
    @Nullable
    public Entity getAttacker() {
        return this.attacker;
    }
    
    public double getDamage() {
        return this.damage;
    }
    
    public void setDamage(final double damage) {
        this.damage = damage;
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
        return VehicleDamageEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return VehicleDamageEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
