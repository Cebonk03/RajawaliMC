/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerChannelEvent;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public class PlayerUnregisterChannelEvent
extends PlayerChannelEvent {
    private static transient /* synthetic */ String IPGlHptOQi = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    @ApiStatus.Internal
    public PlayerUnregisterChannelEvent(@NotNull Player player, @NotNull String channel) {
        super(player, channel);
    }
}

