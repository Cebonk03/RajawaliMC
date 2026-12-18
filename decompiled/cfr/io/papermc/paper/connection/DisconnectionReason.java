/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.connection;

import java.util.Optional;
import org.bukkit.event.player.PlayerKickEvent;

public interface DisconnectionReason {
    public static final DisconnectionReason UNKNOWN = DisconnectionReason.game(PlayerKickEvent.Cause.UNKNOWN);
    public static final DisconnectionReason TIMEOUT = DisconnectionReason.game(PlayerKickEvent.Cause.TIMEOUT);
    public static final DisconnectionReason RESOURCE_PACK_REJECTION = DisconnectionReason.game(PlayerKickEvent.Cause.RESOURCE_PACK_REJECTION);
    public static final DisconnectionReason INVALID_COOKIE = DisconnectionReason.game(PlayerKickEvent.Cause.INVALID_COOKIE);
    public static final DisconnectionReason DUPLICATE_LOGIN_MESSAGE = DisconnectionReason.game(PlayerKickEvent.Cause.DUPLICATE_LOGIN);
    public static final DisconnectionReason INVALID_PAYLOAD = DisconnectionReason.game(PlayerKickEvent.Cause.INVALID_PAYLOAD);

    public Optional<PlayerKickEvent.Cause> game();

    public static DisconnectionReason game(PlayerKickEvent.Cause cause) {
        return new GameEntry(cause);
    }

    public record GameEntry(PlayerKickEvent.Cause gameQuitEvent) implements DisconnectionReason
    {
        private static transient /* synthetic */ String sKUNQzSFcw = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

        @Override
        public Optional<PlayerKickEvent.Cause> game() {
            return Optional.ofNullable(this.gameQuitEvent);
        }
    }
}

