// 
// Decompiled by Procyon v0.6.0
// 

package org.spigotmc.event.player;

import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.Location;
import org.bukkit.event.HandlerList;
import org.bukkit.Warning;
import org.bukkit.event.player.PlayerEvent;

@Warning(value = true, reason = "Listening to this event causes the player to be created early. Using the player from this event will result in undefined behavior. Prefer AsyncPlayerSpawnLocationEvent.")
@Deprecated(since = "1.21.9", forRemoval = true)
public class PlayerSpawnLocationEvent extends PlayerEvent
{
    private static final HandlerList HANDLER_LIST;
    private Location spawnLocation;
    
    public PlayerSpawnLocationEvent(@NotNull final Player player, @NotNull final Location spawnLocation) {
        super(player);
        this.spawnLocation = spawnLocation;
    }
    
    @NotNull
    public Location getSpawnLocation() {
        return this.spawnLocation;
    }
    
    public void setSpawnLocation(@NotNull final Location location) {
        this.spawnLocation = location.clone();
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerSpawnLocationEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerSpawnLocationEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
