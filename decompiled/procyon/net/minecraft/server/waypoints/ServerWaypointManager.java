// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.waypoints;

import net.minecraft.world.waypoints.Waypoint;
import com.google.common.collect.UnmodifiableIterator;
import java.util.Map;
import java.util.Collection;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Sets;
import com.google.common.collect.Tables;
import java.util.Iterator;
import com.google.common.collect.HashBasedTable;
import java.util.HashSet;
import com.google.common.collect.Table;
import net.minecraft.server.level.ServerPlayer;
import java.util.Set;
import net.minecraft.world.waypoints.WaypointTransmitter;
import net.minecraft.world.waypoints.WaypointManager;

public class ServerWaypointManager implements WaypointManager<WaypointTransmitter>
{
    private final Set<WaypointTransmitter> waypoints;
    private final Set<ServerPlayer> players;
    private final Table<ServerPlayer, WaypointTransmitter, WaypointTransmitter.Connection> connections;
    
    public ServerWaypointManager() {
        this.waypoints = new HashSet<WaypointTransmitter>();
        this.players = new HashSet<ServerPlayer>();
        this.connections = (Table<ServerPlayer, WaypointTransmitter, WaypointTransmitter.Connection>)HashBasedTable.create();
    }
    
    @Override
    public void trackWaypoint(final WaypointTransmitter waypoint) {
        this.waypoints.add(waypoint);
        for (final ServerPlayer serverPlayer : this.players) {
            this.createConnection(serverPlayer, waypoint);
        }
    }
    
    @Override
    public void updateWaypoint(final WaypointTransmitter waypoint) {
        if (this.waypoints.contains(waypoint)) {
            final Map<ServerPlayer, WaypointTransmitter.Connection> map = Tables.transpose(this.connections).row(waypoint);
            final Sets.SetView<ServerPlayer> set = Sets.difference(this.players, map.keySet());
            for (final Map.Entry<ServerPlayer, WaypointTransmitter.Connection> entry : ImmutableSet.copyOf((Collection<?>)map.entrySet())) {
                this.updateConnection(entry.getKey(), waypoint, entry.getValue());
            }
            for (final ServerPlayer serverPlayer : set) {
                this.createConnection(serverPlayer, waypoint);
            }
        }
    }
    
    @Override
    public void untrackWaypoint(final WaypointTransmitter waypoint) {
        this.connections.column(waypoint).forEach((serverPlayer, connection) -> connection.disconnect());
        Tables.transpose(this.connections).row(waypoint).clear();
        this.waypoints.remove(waypoint);
    }
    
    public void addPlayer(final ServerPlayer player) {
        this.players.add(player);
        for (final WaypointTransmitter waypointTransmitter : this.waypoints) {
            this.createConnection(player, waypointTransmitter);
        }
        if (player.isTransmittingWaypoint()) {
            this.trackWaypoint((WaypointTransmitter)player);
        }
    }
    
    public void updatePlayer(final ServerPlayer player) {
        final Map<WaypointTransmitter, WaypointTransmitter.Connection> map = this.connections.row(player);
        final Sets.SetView<WaypointTransmitter> set = Sets.difference(this.waypoints, map.keySet());
        for (final Map.Entry<WaypointTransmitter, WaypointTransmitter.Connection> entry : ImmutableSet.copyOf((Collection<?>)map.entrySet())) {
            this.updateConnection(player, entry.getKey(), entry.getValue());
        }
        for (final WaypointTransmitter waypointTransmitter : set) {
            this.createConnection(player, waypointTransmitter);
        }
    }
    
    public void removePlayer(final ServerPlayer player) {
        this.connections.row(player).values().removeIf(connection -> {
            connection.disconnect();
            return true;
        });
        this.untrackWaypoint((WaypointTransmitter)player);
        this.players.remove(player);
    }
    
    public void breakAllConnections() {
        this.connections.values().forEach(WaypointTransmitter.Connection::disconnect);
        this.connections.clear();
    }
    
    public void remakeConnections(final WaypointTransmitter waypoint) {
        for (final ServerPlayer serverPlayer : this.players) {
            this.createConnection(serverPlayer, waypoint);
        }
    }
    
    public Set<WaypointTransmitter> transmitters() {
        return this.waypoints;
    }
    
    private static boolean isLocatorBarEnabledFor(final ServerPlayer player) {
        return player.level().isLocatorBarEnabled;
    }
    
    private void createConnection(final ServerPlayer player, final WaypointTransmitter waypoint) {
        if (player != waypoint && isLocatorBarEnabledFor(player)) {
            waypoint.makeWaypointConnectionWith(player).ifPresentOrElse(connection -> {
                this.connections.put(player, waypoint, connection);
                connection.connect();
            }, () -> {
                final WaypointTransmitter.Connection connection2 = this.connections.remove(player, waypoint);
                if (connection2 != null) {
                    connection2.disconnect();
                }
            });
        }
    }
    
    private void updateConnection(final ServerPlayer player, final WaypointTransmitter waypoint, final WaypointTransmitter.Connection connection) {
        if (player != waypoint && isLocatorBarEnabledFor(player)) {
            if (!connection.isBroken()) {
                connection.update();
            }
            else {
                waypoint.makeWaypointConnectionWith(player).ifPresentOrElse(connection1 -> {
                    connection1.connect();
                    this.connections.put(player, waypoint, connection1);
                }, () -> {
                    connection.disconnect();
                    this.connections.remove(player, waypoint);
                });
            }
        }
    }
}
