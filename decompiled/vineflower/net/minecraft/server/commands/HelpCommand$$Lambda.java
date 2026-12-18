package net.minecraft.server.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;

// $VF: synthetic class
final class HelpCommand$$Lambda implements Command {
   private final CommandDispatcher arg$1;

   private HelpCommand$$Lambda(CommandDispatcher var1) {
      this.arg$1 = var1;
   }

   @Override
   public int run(CommandContext var1) {
      return HelpCommand.lambda$register$3(this.arg$1, var1);
   }
}
