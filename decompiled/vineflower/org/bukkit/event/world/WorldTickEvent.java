package org.bukkit.event.world;

import org.bukkit.World;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class WorldTickEvent extends WorldEvent {
   private static final HandlerList handlers = new HandlerList();

   public WorldTickEvent(@NotNull World world) {
      super(world);
   }

   @NotNull
   @Override
   public HandlerList getHandlers() {
      return handlers;
   }

   @NotNull
   public static HandlerList getHandlerList() {
      return handlers;
   }
}
