package gg.hoplite.silvera.event;

import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.jetbrains.annotations.NotNull;

public final class EventUtil {
   private EventUtil() {
   }

   public static boolean shouldCancelBotEvent(@NotNull Event event) {
      return switch (event) {
         case PlayerBucketFillEvent playerBucketFillEvent -> playerBucketFillEvent.getPlayer().isHopliteBot();
         case PlayerBucketEmptyEvent playerBucketEmptyEvent -> playerBucketEmptyEvent.getPlayer().isHopliteBot();
         case BlockBreakEvent blockBreakEvent -> blockBreakEvent.getPlayer().isHopliteBot();
         case BlockPlaceEvent blockPlaceEvent -> blockPlaceEvent.getPlayer().isHopliteBot();
         default -> false;
      };
   }
}
