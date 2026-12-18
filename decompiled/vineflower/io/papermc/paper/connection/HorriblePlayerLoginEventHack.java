package io.papermc.paper.connection;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.util.StackWalkerUtil;
import java.net.InetSocketAddress;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.plugin.RegisteredListener;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

@NullMarked
public class HorriblePlayerLoginEventHack {
   private static final Logger LOGGER = LogUtils.getClassLogger();
   private static boolean nagged = false;

   public static boolean warnReenterConfiguration(Connection connection) {
      if (!connection.handledLegacyLoginEvent) {
         return false;
      }

      LOGGER.warn(
         "\n============================================================\nWARNING: {} Attempted to use PlayerGameConnection#reenterConfiguration()\n\nThis method currently requires that all plugins installed on the server\nare not listening to the PlayerLoginEvent.\n\nPlease look in your logs for the Plugins listening to this event.\n============================================================",
         StackWalkerUtil.getFirstPluginCaller().getName()
      );
      return true;
   }

   public static @Nullable Component execute(Connection connection, MinecraftServer server, GameProfile profile, PlayerList.LoginResult result) {
      if (PlayerLoginEvent.getHandlerList().getRegisteredListeners().length == 0) {
         return result.message();
      }

      if (!nagged) {
         Set<String> plugins = new HashSet<>();

         for (RegisteredListener listener : PlayerLoginEvent.getHandlerList().getRegisteredListeners()) {
            plugins.add(listener.getPlugin().getName());
         }

         LOGGER.info("You have plugins listening to the PlayerLoginEvent, this will cause re-configuration APIs to be unavailable: {}", plugins);
         nagged = true;
      }

      ServerPlayer player;
      if (connection.savedPlayerForLegacyEvents != null) {
         player = connection.savedPlayerForLegacyEvents;
      } else {
         ServerPlayer serverPlayer = new ServerPlayer(server, server.overworld(), profile, ClientInformation.createDefault());
         connection.savedPlayerForLegacyEvents = serverPlayer;
         player = serverPlayer;
      }

      connection.handledLegacyLoginEvent = true;
      CraftPlayer horribleBukkitPlayer = player.getBukkitEntity();
      PlayerLoginEvent event = new PlayerLoginEvent(
         horribleBukkitPlayer,
         connection.hostname,
         ((InetSocketAddress)connection.getRemoteAddress()).getAddress(),
         ((InetSocketAddress)connection.channel.remoteAddress()).getAddress()
      );
      event.disallow(result.result(), PaperAdventure.asAdventure(result.message()));
      event.callEvent();
      Component finalResult;
      if (event.getResult() == PlayerLoginEvent.Result.ALLOWED) {
         finalResult = null;
      } else {
         finalResult = PaperAdventure.asVanilla(event.kickMessage());
      }

      if (event.getResult() != result.result()) {
         connection.legacySavedLoginEventResultOverride = Optional.ofNullable(finalResult);
      }

      return finalResult;
   }
}
