/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.plugin.messaging;

import io.papermc.paper.connection.PlayerConnection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface PluginMessageListener {
    public void onPluginMessageReceived(@NotNull String var1, @NotNull Player var2, byte @NotNull [] var3);

    @ApiStatus.Experimental
    default public void onPluginMessageReceived(@NotNull String channel, @NotNull PlayerConnection connection, byte @NotNull [] message) {
    }
}

