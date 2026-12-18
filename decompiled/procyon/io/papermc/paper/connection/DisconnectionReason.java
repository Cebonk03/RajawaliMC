// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import org.bukkit.event.player.PlayerKickEvent;
import java.util.Optional;

public interface DisconnectionReason
{
    public static final DisconnectionReason UNKNOWN = game(PlayerKickEvent.Cause.UNKNOWN);
    public static final DisconnectionReason TIMEOUT = game(PlayerKickEvent.Cause.TIMEOUT);
    public static final DisconnectionReason RESOURCE_PACK_REJECTION = game(PlayerKickEvent.Cause.RESOURCE_PACK_REJECTION);
    public static final DisconnectionReason INVALID_COOKIE = game(PlayerKickEvent.Cause.INVALID_COOKIE);
    public static final DisconnectionReason DUPLICATE_LOGIN_MESSAGE = game(PlayerKickEvent.Cause.DUPLICATE_LOGIN);
    public static final DisconnectionReason INVALID_PAYLOAD = game(PlayerKickEvent.Cause.INVALID_PAYLOAD);
    
    Optional<PlayerKickEvent.Cause> game();
    
    default DisconnectionReason game(final PlayerKickEvent.Cause cause) {
        return new GameEntry(cause);
    }
    
    record GameEntry(PlayerKickEvent.Cause gameQuitEvent) implements DisconnectionReason {
        @Override
        public Optional<PlayerKickEvent.Cause> game() {
            return Optional.ofNullable(this.gameQuitEvent);
        }
    }
}
