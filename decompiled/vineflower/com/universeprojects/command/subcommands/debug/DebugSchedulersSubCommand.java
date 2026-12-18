package com.universeprojects.command.subcommands.debug;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.universeprojects.command.util.CommandUtil;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Map.Entry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scheduler.BukkitWorker;

public class DebugSchedulersSubCommand {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher, LiteralCommandNode<CommandSourceStack> parent) {
      dispatcher.register(Commands.literal("universespigot").then(Commands.literal("debugSchedulers").executes(DebugSchedulersSubCommand::execute)));
   }

   private static int execute(CommandContext<CommandSourceStack> context) {
      CommandSourceStack source = context.getSource();
      CommandUtil.sendMessage(source, "Printing scheduler debug on console.");
      printPendingTasks();
      return 1;
   }

   private static void printPendingTasks() {
      Object2IntMap<String> pendingTasks = new Object2IntOpenHashMap<>();
      Object2IntMap<String> pendingAsyncTasks = new Object2IntOpenHashMap<>();
      Object2IntMap<String> activeTasks = new Object2IntOpenHashMap<>();
      collectPendingTasks(pendingTasks, pendingAsyncTasks);
      collectActiveTasks(activeTasks);
      logTasks("Pending synchronous tasks:", pendingTasks);
      logTasks("Pending asynchronous tasks:", pendingAsyncTasks);
      logTasks("Active tasks:", activeTasks);
   }

   private static void collectPendingTasks(Object2IntMap<String> pendingTasks, Object2IntMap<String> pendingAsyncTasks) {
      for (BukkitTask task : Bukkit.getScheduler().getPendingTasks()) {
         String pluginName = task.getOwner().getName();
         if (task.isSync()) {
            pendingTasks.put(pluginName, pendingTasks.getOrDefault(pluginName, 0) + 1);
         } else {
            pendingAsyncTasks.put(pluginName, pendingAsyncTasks.getOrDefault(pluginName, 0) + 1);
         }
      }
   }

   private static void collectActiveTasks(Object2IntMap<String> activeTasks) {
      for (BukkitWorker worker : Bukkit.getScheduler().getActiveWorkers()) {
         String pluginName = worker.getOwner().getName();
         activeTasks.put(pluginName, activeTasks.getOrDefault(pluginName, 0) + 1);
      }
   }

   private static void logTasks(String header, Object2IntMap<String> tasks) {
      Bukkit.getLogger().info(header);

      for (Entry<String, Integer> entry : tasks.object2IntEntrySet()) {
         Bukkit.getLogger().info(entry.getKey() + ": " + entry.getValue());
      }
   }
}
