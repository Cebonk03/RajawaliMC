package io.papermc.paper.command;

import java.util.function.BiConsumer;
import org.bukkit.command.CommandSender;

// $VF: synthetic class
final class PaperVersionCommand$$Lambda implements BiConsumer {
   private final CommandSender arg$1;

   private PaperVersionCommand$$Lambda(CommandSender var1) {
      this.arg$1 = var1;
   }

   @Override
   public void accept(Object var1, Object var2) {
      PaperVersionCommand.lambda$sendVersion$2(this.arg$1, (PaperVersionCommand.ComputedVersion)var1, (Throwable)var2);
   }
}
