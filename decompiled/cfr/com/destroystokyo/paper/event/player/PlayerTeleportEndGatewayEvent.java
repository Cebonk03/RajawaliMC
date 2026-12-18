/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.event.player;

import org.bukkit.Location;
import org.bukkit.block.EndGateway;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class PlayerTeleportEndGatewayEvent
extends PlayerTeleportEvent {
    private final EndGateway gateway;
    private static transient /* synthetic */ String HnfecDjlpd = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerTeleportEndGatewayEvent(Player player, Location from, Location to, EndGateway gateway) {
        super(player, from, to, PlayerTeleportEvent.TeleportCause.END_GATEWAY);
        this.gateway = gateway;
    }

    public EndGateway getGateway() {
        return this.gateway;
    }
}

