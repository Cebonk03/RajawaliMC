// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.event.player;

import com.google.common.collect.ImmutableSet;
import org.bukkit.entity.Player;
import java.util.Set;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.Location;
import org.jspecify.annotations.NullMarked;
import org.bukkit.event.player.PlayerEvent;

@NullMarked
public abstract class AbstractRespawnEvent extends PlayerEvent
{
    protected Location respawnLocation;
    private final boolean isBedSpawn;
    private final boolean isAnchorSpawn;
    private final boolean missingRespawnBlock;
    private final PlayerRespawnEvent.RespawnReason respawnReason;
    private final Set<PlayerRespawnEvent.RespawnFlag> respawnFlags;
    
    protected AbstractRespawnEvent(final Player respawnPlayer, final Location respawnLocation, final boolean isBedSpawn, final boolean isAnchorSpawn, final boolean missingRespawnBlock, final PlayerRespawnEvent.RespawnReason respawnReason) {
        super(respawnPlayer);
        this.respawnLocation = respawnLocation;
        this.isBedSpawn = isBedSpawn;
        this.isAnchorSpawn = isAnchorSpawn;
        this.missingRespawnBlock = missingRespawnBlock;
        this.respawnReason = respawnReason;
        final ImmutableSet.Builder<PlayerRespawnEvent.RespawnFlag> builder = ImmutableSet.builder();
        if (respawnReason == PlayerRespawnEvent.RespawnReason.END_PORTAL) {
            builder.add(PlayerRespawnEvent.RespawnFlag.END_PORTAL);
        }
        if (this.isBedSpawn) {
            builder.add(PlayerRespawnEvent.RespawnFlag.BED_SPAWN);
        }
        if (this.isAnchorSpawn) {
            builder.add(PlayerRespawnEvent.RespawnFlag.ANCHOR_SPAWN);
        }
        this.respawnFlags = builder.build();
    }
    
    public Location getRespawnLocation() {
        return this.respawnLocation.clone();
    }
    
    public boolean isBedSpawn() {
        return this.isBedSpawn;
    }
    
    public boolean isAnchorSpawn() {
        return this.isAnchorSpawn;
    }
    
    public boolean isMissingRespawnBlock() {
        return this.missingRespawnBlock;
    }
    
    public PlayerRespawnEvent.RespawnReason getRespawnReason() {
        return this.respawnReason;
    }
    
    @Deprecated
    public Set<PlayerRespawnEvent.RespawnFlag> getRespawnFlags() {
        return this.respawnFlags;
    }
}
