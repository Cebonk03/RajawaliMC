package net.minecraft.server.commands;

import com.mojang.brigadier.context.CommandContext;
import java.util.List;

// $VF: synthetic class
final class LootCommand$$Lambda implements LootCommand.DropConsumer {
   private LootCommand$$Lambda() {
   }

   @Override
   public int accept(CommandContext var1, List var2, LootCommand.Callback var3) {
      return LootCommand.lambda$addTargets$20(var1, var2, var3);
   }
}
