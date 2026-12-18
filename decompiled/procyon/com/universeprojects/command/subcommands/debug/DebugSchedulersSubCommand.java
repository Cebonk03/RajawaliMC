// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.command.subcommands.debug;

import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Map;
import org.bukkit.scheduler.BukkitWorker;
import java.util.Iterator;
import java.util.List;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.Bukkit;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import com.universeprojects.command.util.CommandUtil;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class DebugSchedulersSubCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final LiteralCommandNode<CommandSourceStack> parent) {
        dispatcher.register(Commands.literal("universespigot").then(Commands.literal("debugSchedulers").executes(DebugSchedulersSubCommand::execute)));
    }
    
    private static int execute(final CommandContext<CommandSourceStack> context) {
        final CommandSourceStack source = context.getSource();
        CommandUtil.sendMessage(source, "Printing scheduler debug on console.");
        printPendingTasks();
        return 1;
    }
    
    private static void printPendingTasks() {
        final Object2IntMap<String> pendingTasks = new Object2IntOpenHashMap<String>();
        final Object2IntMap<String> pendingAsyncTasks = new Object2IntOpenHashMap<String>();
        final Object2IntMap<String> activeTasks = new Object2IntOpenHashMap<String>();
        collectPendingTasks(pendingTasks, pendingAsyncTasks);
        collectActiveTasks(activeTasks);
        logTasks("Pending synchronous tasks:", pendingTasks);
        logTasks("Pending asynchronous tasks:", pendingAsyncTasks);
        logTasks("Active tasks:", activeTasks);
    }
    
    private static void collectPendingTasks(final Object2IntMap<String> pendingTasks, final Object2IntMap<String> pendingAsyncTasks) {
        final List<BukkitTask> pendingSyncTasks = Bukkit.getScheduler().getPendingTasks();
        for (final BukkitTask task : pendingSyncTasks) {
            final String pluginName = task.getOwner().getName();
            if (task.isSync()) {
                pendingTasks.put(pluginName, pendingTasks.getOrDefault(pluginName, 0) + 1);
            }
            else {
                pendingAsyncTasks.put(pluginName, pendingAsyncTasks.getOrDefault(pluginName, 0) + 1);
            }
        }
    }
    
    private static void collectActiveTasks(final Object2IntMap<String> activeTasks) {
        final List<BukkitWorker> activeTasksList = Bukkit.getScheduler().getActiveWorkers();
        for (final BukkitWorker worker : activeTasksList) {
            final String pluginName = worker.getOwner().getName();
            activeTasks.put(pluginName, activeTasks.getOrDefault(pluginName, 0) + 1);
        }
    }
    
    private static void logTasks(final String header, final Object2IntMap<String> tasks) {
        Bukkit.getLogger().info(header);
        for (Map.Entry<String, Integer> entry : tasks.object2IntEntrySet()) {
            Bukkit.getLogger().info((String)entry.getKey() + ": " + String.valueOf(entry.getValue()));
        }
    }
}
