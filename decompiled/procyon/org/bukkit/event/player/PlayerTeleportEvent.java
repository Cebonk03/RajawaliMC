// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus;
import java.util.Collections;
import org.jetbrains.annotations.Nullable;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;
import io.papermc.paper.entity.TeleportFlag;
import java.util.Set;
import org.bukkit.event.HandlerList;

public class PlayerTeleportEvent extends PlayerMoveEvent
{
    private static final HandlerList HANDLER_LIST;
    private final Set<TeleportFlag.Relative> teleportFlags;
    private TeleportCause cause;
    
    @ApiStatus.Internal
    public PlayerTeleportEvent(@NotNull final Player player, @NotNull final Location from, @Nullable final Location to) {
        super(player, from, to);
        this.cause = TeleportCause.UNKNOWN;
        this.teleportFlags = Collections.emptySet();
    }
    
    @ApiStatus.Internal
    public PlayerTeleportEvent(@NotNull final Player player, @NotNull final Location from, @Nullable final Location to, @NotNull final TeleportCause cause) {
        this(player, from, to);
        this.cause = cause;
    }
    
    @ApiStatus.Internal
    public PlayerTeleportEvent(@NotNull final Player player, @NotNull final Location from, @Nullable final Location to, @NotNull final TeleportCause cause, @NotNull final Set<TeleportFlag.Relative> teleportFlags) {
        super(player, from, to);
        this.cause = TeleportCause.UNKNOWN;
        this.cause = cause;
        this.teleportFlags = teleportFlags;
    }
    
    @NotNull
    public TeleportCause getCause() {
        return this.cause;
    }
    
    @NotNull
    public Set<TeleportFlag.Relative> getRelativeTeleportationFlags() {
        return this.teleportFlags;
    }
    
    @Deprecated(forRemoval = true)
    @Contract("-> true")
    public boolean willDismountPlayer() {
        return true;
    }
    
    @NotNull
    @Override
    public HandlerList getHandlers() {
        return PlayerTeleportEvent.HANDLER_LIST;
    }
    
    @NotNull
    public static HandlerList getHandlerList() {
        return PlayerTeleportEvent.HANDLER_LIST;
    }
    
    static {
        HANDLER_LIST = new HandlerList();
    }
    
    public enum TeleportCause
    {
        ENDER_PEARL, 
        COMMAND, 
        PLUGIN, 
        NETHER_PORTAL, 
        END_PORTAL, 
        SPECTATE, 
        END_GATEWAY, 
        CONSUMABLE_EFFECT, 
        DISMOUNT, 
        EXIT_BED, 
        UNKNOWN;
        
        @Deprecated(since = "1.21.5", forRemoval = true)
        public static final TeleportCause CHORUS_FRUIT;
        
        static {
            CHORUS_FRUIT = TeleportCause.CONSUMABLE_EFFECT;
        }
    }
}
