package me.lucko.spark.paper.common.command.modules;

import java.util.List;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.Command;
import me.lucko.spark.paper.common.command.sender.CommandSender;

// $VF: synthetic class
final class SamplerModule$$Lambda implements Command.TabCompleter {
   private SamplerModule$$Lambda() {
   }

   @Override
   public List completions(SparkPlatform var1, CommandSender var2, List var3) {
      return SamplerModule.lambda$registerCommands$0(var1, var2, var3);
   }
}
