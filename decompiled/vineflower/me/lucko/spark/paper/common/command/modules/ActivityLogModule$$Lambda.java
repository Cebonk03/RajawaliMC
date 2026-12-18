package me.lucko.spark.paper.common.command.modules;

import java.util.List;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.Command;
import me.lucko.spark.paper.common.command.sender.CommandSender;

// $VF: synthetic class
final class ActivityLogModule$$Lambda implements Command.TabCompleter {
   private ActivityLogModule$$Lambda() {
   }

   @Override
   public List completions(SparkPlatform var1, CommandSender var2, List var3) {
      return ActivityLogModule.lambda$registerCommands$2(var1, var2, var3);
   }
}
