package io.papermc.paper.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;

// $VF: synthetic class
final class PaperPluginsCommand$$Lambda implements Command {
   private final PaperPluginsCommand arg$1;

   private PaperPluginsCommand$$Lambda(PaperPluginsCommand var1) {
      this.arg$1 = var1;
   }

   @Override
   public int run(CommandContext var1) {
      return this.arg$1.execute(var1);
   }
}
