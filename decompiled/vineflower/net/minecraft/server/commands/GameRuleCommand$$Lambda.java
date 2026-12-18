package net.minecraft.server.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.world.level.gamerules.GameRule;

// $VF: synthetic class
final class GameRuleCommand$$Lambda implements Command {
   private final GameRule arg$1;

   private GameRuleCommand$$Lambda(GameRule var1) {
      this.arg$1 = var1;
   }

   @Override
   public int run(CommandContext var1) {
      return GameRuleCommand.lambda$buildRuleArguments$1(this.arg$1, var1);
   }
}
