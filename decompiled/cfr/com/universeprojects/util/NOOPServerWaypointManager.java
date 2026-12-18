/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.util;

import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.waypoints.ServerWaypointManager;
import net.minecraft.world.waypoints.WaypointTransmitter;

public class NOOPServerWaypointManager
extends ServerWaypointManager {
    private static transient /* synthetic */ String dpXEwsygNf = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @Override
    public void trackWaypoint(WaypointTransmitter waypoint) {
    }

    @Override
    public void updateWaypoint(WaypointTransmitter waypoint) {
    }

    @Override
    public void untrackWaypoint(WaypointTransmitter waypoint) {
    }

    @Override
    public void addPlayer(ServerPlayer player) {
    }

    @Override
    public void updatePlayer(ServerPlayer player) {
    }

    @Override
    public void removePlayer(ServerPlayer player) {
    }

    @Override
    public void breakAllConnections() {
    }

    @Override
    public void remakeConnections(WaypointTransmitter waypoint) {
    }

    @Override
    public Set<WaypointTransmitter> transmitters() {
        return Set.of();
    }
}

