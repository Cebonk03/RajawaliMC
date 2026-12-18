/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.vehicle;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Vehicle;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.vehicle.VehicleEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VehicleDestroyEvent
extends VehicleEvent
implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Entity attacker;
    private boolean cancelled;
    private static transient /* synthetic */ String qCLPoeyFNh = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public VehicleDestroyEvent(@NotNull Vehicle vehicle, @Nullable Entity attacker) {
        super(vehicle);
        this.attacker = attacker;
    }

    @Nullable
    public Entity getAttacker() {
        return this.attacker;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    @NotNull
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @NotNull
    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }
}

