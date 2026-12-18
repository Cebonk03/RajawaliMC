/*
 * Decompiled with CFR 0.152.
 */
package org.bukkit.plugin.messaging;

import io.papermc.paper.connection.PlayerConnection;
import java.util.Set;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.bukkit.plugin.messaging.PluginMessageListenerRegistration;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

public interface Messenger {
    public static final int MAX_MESSAGE_SIZE = 0x100000;
    public static final int MAX_CHANNEL_SIZE = Integer.getInteger("paper.maxCustomChannelName", Short.MAX_VALUE);

    public boolean isReservedChannel(@NotNull String var1);

    public void registerOutgoingPluginChannel(@NotNull Plugin var1, @NotNull String var2);

    public void unregisterOutgoingPluginChannel(@NotNull Plugin var1, @NotNull String var2);

    public void unregisterOutgoingPluginChannel(@NotNull Plugin var1);

    @NotNull
    public PluginMessageListenerRegistration registerIncomingPluginChannel(@NotNull Plugin var1, @NotNull String var2, @NotNull PluginMessageListener var3);

    public void unregisterIncomingPluginChannel(@NotNull Plugin var1, @NotNull String var2, @NotNull PluginMessageListener var3);

    public void unregisterIncomingPluginChannel(@NotNull Plugin var1, @NotNull String var2);

    public void unregisterIncomingPluginChannel(@NotNull Plugin var1);

    @NotNull
    public Set<String> getOutgoingChannels();

    @NotNull
    public Set<String> getOutgoingChannels(@NotNull Plugin var1);

    @NotNull
    public Set<String> getIncomingChannels();

    @NotNull
    public Set<String> getIncomingChannels(@NotNull Plugin var1);

    @NotNull
    public Set<PluginMessageListenerRegistration> getIncomingChannelRegistrations(@NotNull Plugin var1);

    @NotNull
    public Set<PluginMessageListenerRegistration> getIncomingChannelRegistrations(@NotNull String var1);

    @NotNull
    public Set<PluginMessageListenerRegistration> getIncomingChannelRegistrations(@NotNull Plugin var1, @NotNull String var2);

    public boolean isRegistrationValid(@NotNull PluginMessageListenerRegistration var1);

    public boolean isIncomingChannelRegistered(@NotNull Plugin var1, @NotNull String var2);

    public boolean isOutgoingChannelRegistered(@NotNull Plugin var1, @NotNull String var2);

    @Deprecated
    public void dispatchIncomingMessage(@NotNull Player var1, @NotNull String var2, byte @NotNull [] var3);

    @ApiStatus.Experimental
    public void dispatchIncomingMessage(@NotNull PlayerConnection var1, @NotNull String var2, byte @NotNull [] var3);
}

