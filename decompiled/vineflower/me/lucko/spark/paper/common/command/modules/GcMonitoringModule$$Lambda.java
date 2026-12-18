package me.lucko.spark.paper.common.command.modules;

import me.lucko.spark.paper.common.SparkPlatform;
import me.lucko.spark.paper.common.command.Arguments;
import me.lucko.spark.paper.common.command.Command;
import me.lucko.spark.paper.common.command.CommandResponseHandler;
import me.lucko.spark.paper.common.command.sender.CommandSender;

// $VF: synthetic class
final class GcMonitoringModule$$Lambda implements Command.Executor {
   private final GcMonitoringModule arg$1;

   private GcMonitoringModule$$Lambda(GcMonitoringModule var1) {
      this.arg$1 = var1;
   }

   @Override
   public void execute(SparkPlatform var1, CommandSender var2, CommandResponseHandler var3, Arguments var4) {
      this.arg$1.lambda$registerCommands$1(var1, var2, var3, var4);
   }
}
