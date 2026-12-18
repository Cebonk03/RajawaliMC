// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.util;

import net.minecraft.world.waypoints.Waypoint;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.waypoints.WaypointTransmitter;
import net.minecraft.server.waypoints.ServerWaypointManager;

public class NOOPServerWaypointManager extends ServerWaypointManager
{
    @Override
    public void trackWaypoint(final WaypointTransmitter waypoint) {
    }
    
    @Override
    public void updateWaypoint(final WaypointTransmitter waypoint) {
    }
    
    @Override
    public void untrackWaypoint(final WaypointTransmitter waypoint) {
    }
    
    @Override
    public void addPlayer(final ServerPlayer player) {
    }
    
    @Override
    public void updatePlayer(final ServerPlayer player) {
    }
    
    @Override
    public void removePlayer(final ServerPlayer player) {
    }
    
    @Override
    public void breakAllConnections() {
    }
    
    @Override
    public void remakeConnections(final WaypointTransmitter waypoint) {
    }
    
    @Override
    public Set<WaypointTransmitter> transmitters() {
        return Set.of();
    }
}
