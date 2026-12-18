package com.universeprojects.command.util;

import io.papermc.paper.adventure.PaperAdventure;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.entity.Player;

public class CommandUtil {
   private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
   private static final String PREFIX = "<bold><#12fff6>UniverseSpigot »</bold> <#e8f9f9>";

   public static String getPrefix() {
      return "<bold><#12fff6>UniverseSpigot »</bold> <#e8f9f9>";
   }

   public static void sendMessage(CommandSourceStack source, String message) {
      Component component = MINI_MESSAGE.deserialize("<bold><#12fff6>UniverseSpigot »</bold> <#e8f9f9>" + message);
      source.sendSuccess(() -> PaperAdventure.asVanilla(component), true);
   }

   public static void sendError(CommandSourceStack source, String message) {
      Component component = MINI_MESSAGE.deserialize("<bold><#12fff6>UniverseSpigot »</bold> <#e8f9f9>" + message);
      source.sendFailure(PaperAdventure.asVanilla(component));
   }

   public static List<World> getWorldsFromName(String worldName) {
      if ("*".equals(worldName)) {
         return Bukkit.getWorlds();
      }

      World world = Bukkit.getWorld(worldName);
      return world != null ? List.of(world) : List.of();
   }

   public static World getPlayerWorld(CommandSourceStack source) {
      return source.getEntity() instanceof Player player ? player.getWorld() : null;
   }

   public static int parseDistance(String arg, int defaultValue) {
      try {
         int distance = Integer.parseInt(arg);
         return distance > 0 ? distance : defaultValue;
      } catch (NumberFormatException e) {
         return defaultValue;
      }
   }

   public static ServerLevel getServerLevel(World world) {
      return ((CraftWorld)world).getHandle();
   }

   public static PrimaryLevelData getLevelData(World world) {
      return getServerLevel(world).serverLevelData;
   }
}
