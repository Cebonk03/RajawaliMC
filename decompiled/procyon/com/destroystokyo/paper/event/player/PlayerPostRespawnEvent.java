// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jspecify.annotations.NullMarked;
import io.papermc.paper.event.player.AbstractRespawnEvent;

@NullMarked
public class PlayerPostRespawnEvent extends AbstractRespawnEvent
{
    private static final HandlerList HANDLER_LIST;
    
    @ApiStatus.Internal
    public PlayerPostRespawnEvent(final Player respawnPlayer, final Location respawnLocation, final boolean isBedSpawn, final boolean isAnchorSpawn, final boolean missingRespawnBlock, final PlayerRespawnEvent.RespawnReason respawnReason) {
        super(respawnPlayer, respawnLocation, isBedSpawn, isAnchorSpawn, missingRespawnBlock, respawnReason);
    }
    
    @ApiStatus.Obsolete
    public Location getRespawnedLocation() {
        return super.getRespawnLocation();
    }
    
    @Override
    public HandlerList getHandlers() {
        return PlayerPostRespawnEvent.HANDLER_LIST;
    }
    
    public static HandlerList getHandlerList() {
        return PlayerPostRespawnEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
}
