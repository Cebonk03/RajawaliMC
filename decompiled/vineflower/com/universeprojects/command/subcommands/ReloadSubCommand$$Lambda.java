package com.universeprojects.command.subcommands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;

// $VF: synthetic class
final class ReloadSubCommand$$Lambda implements Command {
   private ReloadSubCommand$$Lambda() {
   }

   @Override
   public int run(CommandContext var1) {
      return ReloadSubCommand.execute(var1);
   }
}
