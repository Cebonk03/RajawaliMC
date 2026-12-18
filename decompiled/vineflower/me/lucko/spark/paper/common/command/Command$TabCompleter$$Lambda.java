package me.lucko.spark.paper.common.command;

import java.util.List;
import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.sender.CommandSender;

// $VF: synthetic class
final class Command$TabCompleter$$Lambda implements Command.TabCompleter {
   private Command$TabCompleter$$Lambda() {
   }

   @Override
   public List completions(SparkPlatform var1, CommandSender var2, List var3) {
      return Command.TabCompleter.lambda$empty$0(var1, var2, var3);
   }
}
