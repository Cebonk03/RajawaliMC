package gg.hoplite.silvera.event.player;

import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

public class AttackCooldownUpdateEvent extends PlayerEvent implements Cancellable {
   private static final HandlerList handlers = new HandlerList();
   private boolean cancelled;

   public AttackCooldownUpdateEvent(@NotNull Player who) {
      super(who);
   }

   @NotNull
   @Override
   public HandlerList getHandlers() {
      return handlers;
   }

   @Override
   public boolean isCancelled() {
      return this.cancelled;
   }

   @Override
   public void setCancelled(boolean cancel) {
      this.cancelled = cancel;
   }

   @NotNull
   public static HandlerList getHandlerList() {
      return handlers;
   }
}
