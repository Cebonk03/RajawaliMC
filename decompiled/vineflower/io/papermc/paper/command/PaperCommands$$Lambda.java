package io.papermc.paper.command;

import java.util.function.BiConsumer;
import net.minecraft.server.MinecraftServer;
import org.bukkit.command.Command;

// $VF: synthetic class
final class PaperCommands$$Lambda implements BiConsumer {
   private final MinecraftServer arg$1;

   private PaperCommands$$Lambda(MinecraftServer var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      PaperCommands.lambda$registerCommands$0(this.arg$1, (String)var1, (Command)var2);
   }
}
