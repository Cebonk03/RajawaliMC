package net.minecraft.server.commands.data;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;

// $VF: synthetic class
final class DataCommands$$Lambda implements Command {
   private final DataCommands.DataProvider arg$1;
   private final DataCommands.DataManipulator arg$2;

   private DataCommands$$Lambda(DataCommands.DataProvider var1, DataCommands.DataManipulator var2) {
      this.arg$1 = var1;
      this.arg$2 = var2;
   }

   @Override
   public int run(CommandContext var1) {
      return DataCommands.lambda$decorateModification$35(this.arg$1, this.arg$2, var1);
   }
}
