// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.ApiStatus;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import io.papermc.paper.event.player.AbstractRespawnEvent;

public class PlayerRespawnEvent extends AbstractRespawnEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @Deprecated(since = "1.16.1", forRemoval = true)
    @ApiStatus.Internal
    public PlayerRespawnEvent(@NotNull final Player respawnPlayer, @NotNull final Location respawnLocation, final boolean isBedSpawn) {
        this(respawnPlayer, respawnLocation, isBedSpawn, false);
    }
    
    @Deprecated(since = "1.19.4", forRemoval = true)
    @ApiStatus.Internal
    public PlayerRespawnEvent(@NotNull final Player respawnPlayer, @NotNull final Location respawnLocation, final boolean isBedSpawn, final boolean isAnchorSpawn) {
        this(respawnPlayer, respawnLocation, isBedSpawn, isAnchorSpawn, false, RespawnReason.PLUGIN);
    }
    
    @ApiStatus.Internal
    public PlayerRespawnEvent(@NotNull final Player respawnPlayer, @NotNull final Location respawnLocation, final boolean isBedSpawn, final boolean isAnchorSpawn, final boolean missingRespawnBlock, @NotNull final RespawnReason respawnReason) {
        super(respawnPlayer, respawnLocation, isBedSpawn, isAnchorSpawn, missingRespawnBlock, respawnReason);
    }
    
    public void setRespawnLocation(@NotNull final Location respawnLocation) {
        Preconditions.checkArgument(respawnLocation != null, (Object)"Respawn location can not be null");
        Preconditions.checkArgument(respawnLocation.getWorld() != null, (Object)"Respawn world can not be null");
        this.respawnLocation = respawnLocation.clone();
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerRespawnEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerRespawnEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum RespawnReason
    {
        DEATH, 
        END_PORTAL, 
        PLUGIN;
    }
    
    public enum RespawnFlag
    {
        BED_SPAWN, 
        ANCHOR_SPAWN, 
        END_PORTAL;
    }
}
