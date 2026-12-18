package io.papermc.paper.adventure;

import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.minecraft.server.level.ServerPlayer;
import org.bukkit.ChatColor;
import org.bukkit.craftbukkit.entity.CraftPlayer;

public final class DisplayNames {
   private DisplayNames() {
   }

   public static String getLegacy(CraftPlayer player) {
      return getLegacy(player.getHandle());
   }

   public static String getLegacy(ServerPlayer player) {
      String legacy = player.displayName;
      return legacy != null
         ? LegacyComponentSerializer.legacySection().serialize(player.adventure$displayName) + ChatColor.getLastColors(player.displayName)
         : LegacyComponentSerializer.legacySection().serialize(player.adventure$displayName);
   }
}
