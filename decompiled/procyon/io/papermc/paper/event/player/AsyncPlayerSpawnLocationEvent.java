// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import org.bukkit.Location;
import io.papermc.paper.connection.PlayerConfigurationConnection;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.Event;

@NullMarked
@ApiStatus.Experimental
public class AsyncPlayerSpawnLocationEvent extends Event
{
    private static final HandlerList HANDLER_LIST;
    private final PlayerConfigurationConnection connection;
    private final boolean newPlayer;
    private Location spawnLocation;
    
    @ApiStatus.Internal
    public AsyncPlayerSpawnLocationEvent(final PlayerConfigurationConnection connection, final Location spawnLocation, final boolean newPlayer) {
        super(true);
        this.connection = connection;
        this.spawnLocation = spawnLocation;
        this.newPlayer = newPlayer;
    }
    
    public PlayerConfigurationConnection getConnection() {
        return this.connection;
    }
    
    public Location getSpawnLocation() {
        return this.spawnLocation;
    }
    
    public void setSpawnLocation(final Location location) {
        this.spawnLocation = location.clone();
    }
    
    public boolean isNewPlayer() {
        return this.newPlayer;
    }
    
    @Override
    public HandlerList getHandlers() {
        return AsyncPlayerSpawnLocationEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return AsyncPlayerSpawnLocationEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
