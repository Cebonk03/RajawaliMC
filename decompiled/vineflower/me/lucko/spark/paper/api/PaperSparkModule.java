package me.lucko.spark.paper.api;

import java.util.Collection;
import java.util.List;
import java.util.logging.Logger;
import me.lucko.spark.paper.PaperSparkPlugin;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;

public interface PaperSparkModule {
   static PaperSparkModule create(Compatibility compatibility, Server server, Logger logger, PaperScheduler scheduler, PaperClassLookup classLookup) {
      return new PaperSparkPlugin(server, logger, scheduler, classLookup);
   }

   void enable();

   void disable();

   void executeCommand(CommandSender var1, String[] var2);

   List<String> tabComplete(CommandSender var1, String[] var2);

   boolean hasPermission(CommandSender var1);

   Collection<String> getPermissions();

   void onServerTickStart();

   void onServerTickEnd(double var1);
}
