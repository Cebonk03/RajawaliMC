/*
 * Decompiled with CFR 0.152.
 */
package com.destroystokyo.paper.event.entity;

import org.bukkit.Location;
import org.bukkit.block.EndGateway;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class EntityTeleportEndGatewayEvent
extends EntityTeleportEvent {
    private final EndGateway gateway;
    private static transient /* synthetic */ String DFHetJbwfg = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public EntityTeleportEndGatewayEvent(Entity entity, Location from, Location to, EndGateway gateway) {
        super(entity, from, to);
        this.gateway = gateway;
    }

    public EndGateway getGateway() {
        return this.gateway;
    }
}

