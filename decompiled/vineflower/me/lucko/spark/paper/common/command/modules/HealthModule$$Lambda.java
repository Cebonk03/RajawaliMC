package me.lucko.spark.paper.common.command.modules;

import java.util.List;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.Command;
import me.lucko.spark.paper.common.command.sender.CommandSender;

// $VF: synthetic class
final class HealthModule$$Lambda implements Command.TabCompleter {
   private HealthModule$$Lambda() {
   }

   @Override
   public List completions(SparkPlatform var1, CommandSender var2, List var3) {
      return HealthModule.lambda$registerCommands$1(var1, var2, var3);
   }
}
