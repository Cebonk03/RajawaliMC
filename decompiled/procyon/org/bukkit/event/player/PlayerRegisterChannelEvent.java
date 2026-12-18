// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.event.player;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;
import org.bukkit.entity.Player;

public class PlayerRegisterChannelEvent extends PlayerChannelEvent
{
    @ApiStatus.Internal
    public PlayerRegisterChannelEvent(@NotNull final Player player, @NotNull final String channel) {
        super(player, channel);
    }
}
