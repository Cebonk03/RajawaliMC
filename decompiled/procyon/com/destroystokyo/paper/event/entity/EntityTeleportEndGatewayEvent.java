// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.entity;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.block.EndGateway;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.entity.EntityTeleportEvent;

@NullMarked
public class EntityTeleportEndGatewayEvent extends EntityTeleportEvent
{
    private final EndGateway gateway;
    
    @ApiStatus.Internal
    public EntityTeleportEndGatewayEvent(final Entity entity, final Location from, final Location to, final EndGateway gateway) {
        super(entity, from, to);
        this.gateway = gateway;
    }
    
    public EndGateway getGateway() {
        return this.gateway;
    }
}
