/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.command.subcommands.debug;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.universeprojects.command.util.CommandUtil;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scheduler.BukkitWorker;

public class DebugSchedulersSubCommand {
    private static transient /* synthetic */ String advZxjExgG = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, LiteralCommandNode<CommandSourceStack> parent) {
        dispatcher.register((LiteralArgumentBuilder)Commands.literal("universespigot").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("debugSchedulers").executes(DebugSchedulersSubCommand::execute)));
    }

    private static int execute(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        CommandUtil.sendMessage(source, "Printing scheduler debug on console.");
        DebugSchedulersSubCommand.printPendingTasks();
        return 1;
    }

    private static void printPendingTasks() {
        Object2IntOpenHashMap<String> pendingTasks = new Object2IntOpenHashMap<String>();
        Object2IntOpenHashMap<String> pendingAsyncTasks = new Object2IntOpenHashMap<String>();
        Object2IntOpenHashMap<String> activeTasks = new Object2IntOpenHashMap<String>();
        DebugSchedulersSubCommand.collectPendingTasks(pendingTasks, pendingAsyncTasks);
        DebugSchedulersSubCommand.collectActiveTasks(activeTasks);
        DebugSchedulersSubCommand.logTasks("Pending synchronous tasks:", pendingTasks);
        DebugSchedulersSubCommand.logTasks("Pending asynchronous tasks:", pendingAsyncTasks);
        DebugSchedulersSubCommand.logTasks("Active tasks:", activeTasks);
    }

    private static void collectPendingTasks(Object2IntMap<String> pendingTasks, Object2IntMap<String> pendingAsyncTasks) {
        List<BukkitTask> pendingSyncTasks = Bukkit.getScheduler().getPendingTasks();
        for (BukkitTask task : pendingSyncTasks) {
            String pluginName = task.getOwner().getName();
            if (task.isSync()) {
                pendingTasks.put(pluginName, pendingTasks.getOrDefault((Object)pluginName, 0) + 1);
                continue;
            }
            pendingAsyncTasks.put(pluginName, pendingAsyncTasks.getOrDefault((Object)pluginName, 0) + 1);
        }
    }

    private static void collectActiveTasks(Object2IntMap<String> activeTasks) {
        List<BukkitWorker> activeTasksList = Bukkit.getScheduler().getActiveWorkers();
        for (BukkitWorker worker : activeTasksList) {
            String pluginName = worker.getOwner().getName();
            activeTasks.put(pluginName, activeTasks.getOrDefault((Object)pluginName, 0) + 1);
        }
    }

    private static void logTasks(String header, Object2IntMap<String> tasks) {
        Bukkit.getLogger().info(header);
        for (Map.Entry entry : tasks.object2IntEntrySet()) {
            Bukkit.getLogger().info((String)entry.getKey() + ": " + String.valueOf(entry.getValue()));
        }
    }
}

