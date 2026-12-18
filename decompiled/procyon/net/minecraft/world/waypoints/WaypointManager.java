// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.world.waypoints;

public interface WaypointManager<T extends Waypoint>
{
    void trackWaypoint(final T p0);
    
    void updateWaypoint(final T p0);
    
    void untrackWaypoint(final T p0);
}
