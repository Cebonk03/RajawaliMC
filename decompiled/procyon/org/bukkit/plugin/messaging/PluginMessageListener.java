// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin.messaging;

import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.connection.PlayerConnection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface PluginMessageListener
{
    void onPluginMessageReceived(@NotNull final String p0, @NotNull final Player p1, final byte[] p2);
    
    @ApiStatus.Experimental
    default void onPluginMessageReceived(@NotNull final String channel, @NotNull final PlayerConnection connection, final byte[] message) {
    }
}
