package com.universeprojects.command.subcommands.debug;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;

// $VF: synthetic class
final class DebugSchedulersSubCommand$$Lambda implements Command {
   private DebugSchedulersSubCommand$$Lambda() {
   }

   @Override
   public int run(CommandContext var1) {
      return DebugSchedulersSubCommand.execute(var1);
   }
}
