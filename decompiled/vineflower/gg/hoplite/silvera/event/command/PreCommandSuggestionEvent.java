package gg.hoplite.silvera.event.command;

import java.util.Map;
import org.bukkit.command.Command;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class PreCommandSuggestionEvent extends Event {
   private static final HandlerList handlers = new HandlerList();
   private final Map<String, Command> knownCommands;

   public PreCommandSuggestionEvent(Map<String, Command> knownCommands) {
      this.knownCommands = knownCommands;
   }

   @NotNull
   public Map<String, Command> getKnownCommands() {
      return this.knownCommands;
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
