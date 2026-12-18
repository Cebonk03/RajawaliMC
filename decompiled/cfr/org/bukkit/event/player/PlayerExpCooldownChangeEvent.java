/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class PlayerExpCooldownChangeEvent
extends PlayerEvent {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final ChangeReason reason;
    private int newCooldown;
    private static transient /* synthetic */ String TvBMXOKIdG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerExpCooldownChangeEvent(@NotNull Player player, int newCooldown, @NotNull ChangeReason reason) {
        super(player);
        this.newCooldown = newCooldown;
        this.reason = reason;
    }

    @NotNull
    public ChangeReason getReason() {
        return this.reason;
    }

    public int getNewCooldown() {
        return this.newCooldown;
    }

    public void setNewCooldown(int newCooldown) {
        this.newCooldown = newCooldown;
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

    public static enum ChangeReason {
        PICKUP_ORB,
        PLUGIN;

    }
}

