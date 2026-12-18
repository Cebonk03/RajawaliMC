/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.command;

import io.papermc.paper.FeatureHooks;
import io.papermc.paper.command.CommandUtil;
import io.papermc.paper.command.PaperSubcommand;
import io.papermc.paper.command.subcommands.DumpItemCommand;
import io.papermc.paper.command.subcommands.DumpListenersCommand;
import io.papermc.paper.command.subcommands.DumpPluginsCommand;
import io.papermc.paper.command.subcommands.EntityCommand;
import io.papermc.paper.command.subcommands.HeapDumpCommand;
import io.papermc.paper.command.subcommands.MobcapsCommand;
import io.papermc.paper.command.subcommands.ReloadCommand;
import io.papermc.paper.command.subcommands.SyncLoadInfoCommand;
import io.papermc.paper.command.subcommands.VersionCommand;
import it.unimi.dsi.fastutil.Pair;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.minecraft.util.Util;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.PluginManager;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(value=NonNull.class)
public final class PaperCommand
extends Command {
    static final String BASE_PERM = "bukkit.command.paper.";
    private static final Map<String, PaperSubcommand> SUBCOMMANDS = Util.make(() -> {
        HashMap<Set<String>, PaperSubcommand> commands = new HashMap<Set<String>, PaperSubcommand>();
        commands.put(Set.of("heap"), new HeapDumpCommand());
        commands.put(Set.of("entity"), new EntityCommand());
        commands.put(Set.of("reload"), new ReloadCommand());
        commands.put(Set.of("version"), new VersionCommand());
        commands.put(Set.of("dumpplugins"), new DumpPluginsCommand());
        commands.put(Set.of("syncloadinfo"), new SyncLoadInfoCommand());
        commands.put(Set.of("dumpitem"), new DumpItemCommand());
        commands.put(Set.of("mobcaps", "playermobcaps"), new MobcapsCommand());
        commands.put(Set.of("dumplisteners"), new DumpListenersCommand());
        FeatureHooks.registerPaperCommands(commands);
        return commands.entrySet().stream().flatMap(entry -> ((Set)entry.getKey()).stream().map(s -> Map.entry(s, (PaperSubcommand)entry.getValue()))).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    });
    private static final Set<String> COMPLETABLE_SUBCOMMANDS = SUBCOMMANDS.entrySet().stream().filter(entry -> ((PaperSubcommand)entry.getValue()).tabCompletes()).map(Map.Entry::getKey).collect(Collectors.toSet());
    private static final Map<String, String> ALIASES = Util.make(() -> {
        HashMap<String, Set<String>> aliases = new HashMap<String, Set<String>>();
        aliases.put("version", Set.of("ver"));
        return aliases.entrySet().stream().flatMap(entry -> ((Set)entry.getValue()).stream().map(s -> Map.entry(s, (String)entry.getKey()))).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    });
    private static transient /* synthetic */ String lvqHEpONpl = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperCommand(String name) {
        super(name);
        this.description = "Paper related commands";
        this.usageMessage = "/paper [" + String.join((CharSequence)" | ", SUBCOMMANDS.keySet()) + "]";
        ArrayList<String> permissions = new ArrayList<String>();
        permissions.add("bukkit.command.paper");
        permissions.addAll(SUBCOMMANDS.keySet().stream().map(s -> BASE_PERM + s).toList());
        this.setPermission(String.join((CharSequence)";", permissions));
        PluginManager pluginManager = Bukkit.getServer().getPluginManager();
        for (String perm : permissions) {
            pluginManager.addPermission(new Permission(perm, PermissionDefault.OP));
        }
    }

    private static boolean testPermission(CommandSender sender, String permission) {
        if (sender.hasPermission(BASE_PERM + permission) || sender.hasPermission("bukkit.command.paper")) {
            return true;
        }
        sender.sendMessage(Bukkit.permissionMessage());
        return false;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args, @Nullable Location location) throws IllegalArgumentException {
        if (args.length <= 1) {
            return CommandUtil.getListMatchingLast(sender, args, COMPLETABLE_SUBCOMMANDS);
        }
        @Nullable Pair<String, PaperSubcommand> subCommand = PaperCommand.resolveCommand(args[0]);
        if (subCommand != null) {
            return subCommand.second().tabComplete(sender, subCommand.first(), Arrays.copyOfRange(args, 1, args.length));
        }
        return Collections.emptyList();
    }

    @Override
    public boolean execute(CommandSender sender, String commandLabel, String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: " + this.usageMessage, (TextColor)NamedTextColor.RED));
            return false;
        }
        @Nullable Pair<String, PaperSubcommand> subCommand = PaperCommand.resolveCommand(args[0]);
        if (subCommand == null) {
            sender.sendMessage(Component.text("Usage: " + this.usageMessage, (TextColor)NamedTextColor.RED));
            return false;
        }
        if (!PaperCommand.testPermission(sender, subCommand.first())) {
            return true;
        }
        String[] choppedArgs = Arrays.copyOfRange(args, 1, args.length);
        return subCommand.second().execute(sender, subCommand.first(), choppedArgs);
    }

    private static @Nullable Pair<String, PaperSubcommand> resolveCommand(String label) {
        String command;
        @Nullable PaperSubcommand subCommand = SUBCOMMANDS.get(label = label.toLowerCase(Locale.ROOT));
        if (subCommand == null && (command = ALIASES.get(label)) != null) {
            label = command;
            subCommand = SUBCOMMANDS.get(command);
        }
        if (subCommand != null) {
            return Pair.of(label, subCommand);
        }
        return null;
    }
}

