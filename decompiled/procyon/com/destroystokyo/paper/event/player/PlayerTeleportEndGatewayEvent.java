// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.block.EndGateway;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerTeleportEvent;

@NullMarked
public class PlayerTeleportEndGatewayEvent extends PlayerTeleportEvent
{
    private final EndGateway gateway;
    
    @ApiStatus.Internal
    public PlayerTeleportEndGatewayEvent(final Player player, final Location from, final Location to, final EndGateway gateway) {
        super(player, from, to, TeleportCause.END_GATEWAY);
        this.gateway = gateway;
    }
    
    public EndGateway getGateway() {
        return this.gateway;
    }
}
