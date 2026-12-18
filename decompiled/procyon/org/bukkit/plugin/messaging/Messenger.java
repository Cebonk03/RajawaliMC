// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin.messaging;

import org.jetbrains.annotations.ApiStatus;
import io.papermc.paper.connection.PlayerConnection;
import org.bukkit.entity.Player;
import java.util.Set;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public interface Messenger
{
    public static final int MAX_MESSAGE_SIZE = 1048576;
    public static final int MAX_CHANNEL_SIZE = Integer.getInteger("paper.maxCustomChannelName", 32767);
    
    boolean isReservedChannel(@NotNull final String p0);
    
    void registerOutgoingPluginChannel(@NotNull final Plugin p0, @NotNull final String p1);
    
    void unregisterOutgoingPluginChannel(@NotNull final Plugin p0, @NotNull final String p1);
    
    void unregisterOutgoingPluginChannel(@NotNull final Plugin p0);
    
    @NotNull
    PluginMessageListenerRegistration registerIncomingPluginChannel(@NotNull final Plugin p0, @NotNull final String p1, @NotNull final PluginMessageListener p2);
    
    void unregisterIncomingPluginChannel(@NotNull final Plugin p0, @NotNull final String p1, @NotNull final PluginMessageListener p2);
    
    void unregisterIncomingPluginChannel(@NotNull final Plugin p0, @NotNull final String p1);
    
    void unregisterIncomingPluginChannel(@NotNull final Plugin p0);
    
    @NotNull
    Set<String> getOutgoingChannels();
    
    @NotNull
    Set<String> getOutgoingChannels(@NotNull final Plugin p0);
    
    @NotNull
    Set<String> getIncomingChannels();
    
    @NotNull
    Set<String> getIncomingChannels(@NotNull final Plugin p0);
    
    @NotNull
    Set<PluginMessageListenerRegistration> getIncomingChannelRegistrations(@NotNull final Plugin p0);
    
    @NotNull
    Set<PluginMessageListenerRegistration> getIncomingChannelRegistrations(@NotNull final String p0);
    
    @NotNull
    Set<PluginMessageListenerRegistration> getIncomingChannelRegistrations(@NotNull final Plugin p0, @NotNull final String p1);
    
    boolean isRegistrationValid(@NotNull final PluginMessageListenerRegistration p0);
    
    boolean isIncomingChannelRegistered(@NotNull final Plugin p0, @NotNull final String p1);
    
    boolean isOutgoingChannelRegistered(@NotNull final Plugin p0, @NotNull final String p1);
    
    @Deprecated
    void dispatchIncomingMessage(@NotNull final Player p0, @NotNull final String p1, final byte[] p2);
    
    @ApiStatus.Experimental
    void dispatchIncomingMessage(@NotNull final PlayerConnection p0, @NotNull final String p1, final byte[] p2);
}
