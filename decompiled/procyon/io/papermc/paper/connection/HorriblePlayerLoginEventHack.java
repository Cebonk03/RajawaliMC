// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import com.mojang.logging.LogUtils;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.plugin.RegisteredListener;
import java.util.Set;
import java.util.Optional;
import io.papermc.paper.adventure.PaperAdventure;
import org.bukkit.entity.Player;
import java.net.InetSocketAddress;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ClientInformation;
import java.util.HashSet;
import org.bukkit.event.player.PlayerLoginEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.players.PlayerList;
import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import io.papermc.paper.util.StackWalkerUtil;
import net.minecraft.network.Connection;
import org.slf4j.Logger;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class HorriblePlayerLoginEventHack
{
    private static final Logger LOGGER;
    private static boolean nagged;
    
    public static boolean warnReenterConfiguration(final Connection connection) {
        if (!connection.handledLegacyLoginEvent) {
            return false;
        }
        HorriblePlayerLoginEventHack.LOGGER.warn("\n============================================================\nWARNING: {} Attempted to use PlayerGameConnection#reenterConfiguration()\n\nThis method currently requires that all plugins installed on the server\nare not listening to the PlayerLoginEvent.\n\nPlease look in your logs for the Plugins listening to this event.\n============================================================", StackWalkerUtil.getFirstPluginCaller().getName());
        return true;
    }
    
    public static Component execute(final Connection connection, final MinecraftServer server, final GameProfile profile, final PlayerList.LoginResult result) {
        if (PlayerLoginEvent.getHandlerList().getRegisteredListeners().length == 0) {
            return result.message();
        }
        if (!HorriblePlayerLoginEventHack.nagged) {
            final Set<String> plugins = new HashSet<String>();
            for (final RegisteredListener listener : PlayerLoginEvent.getHandlerList().getRegisteredListeners()) {
                plugins.add(listener.getPlugin().getName());
            }
            HorriblePlayerLoginEventHack.LOGGER.info("You have plugins listening to the PlayerLoginEvent, this will cause re-configuration APIs to be unavailable: {}", plugins);
            HorriblePlayerLoginEventHack.nagged = true;
        }
        ServerPlayer player;
        if (connection.savedPlayerForLegacyEvents != null) {
            player = connection.savedPlayerForLegacyEvents;
        }
        else {
            final ServerPlayer serverPlayer = new ServerPlayer(server, server.overworld(), profile, ClientInformation.createDefault());
            connection.savedPlayerForLegacyEvents = serverPlayer;
            player = serverPlayer;
        }
        connection.handledLegacyLoginEvent = true;
        final CraftPlayer horribleBukkitPlayer = player.getBukkitEntity();
        final PlayerLoginEvent event = new PlayerLoginEvent(horribleBukkitPlayer, connection.hostname, ((InetSocketAddress)connection.getRemoteAddress()).getAddress(), ((InetSocketAddress)connection.channel.remoteAddress()).getAddress());
        event.disallow(result.result(), PaperAdventure.asAdventure(result.message()));
        event.callEvent();
        Component finalResult;
        if (event.getResult() == PlayerLoginEvent.Result.ALLOWED) {
            finalResult = null;
        }
        else {
            finalResult = PaperAdventure.asVanilla(event.kickMessage());
        }
        if (event.getResult() != result.result()) {
            connection.legacySavedLoginEventResultOverride = Optional.ofNullable(finalResult);
        }
        return finalResult;
    }
    
    static {
        LOGGER = LogUtils.getClassLogger();
        HorriblePlayerLoginEventHack.nagged = false;
    }
}
