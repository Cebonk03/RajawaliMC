// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command;

import java.util.stream.Collector;
import net.minecraft.util.Util;
import io.papermc.paper.FeatureHooks;
import io.papermc.paper.command.subcommands.DumpListenersCommand;
import io.papermc.paper.command.subcommands.MobcapsCommand;
import io.papermc.paper.command.subcommands.DumpItemCommand;
import io.papermc.paper.command.subcommands.SyncLoadInfoCommand;
import io.papermc.paper.command.subcommands.DumpPluginsCommand;
import io.papermc.paper.command.subcommands.VersionCommand;
import io.papermc.paper.command.subcommands.ReloadCommand;
import io.papermc.paper.command.subcommands.EntityCommand;
import io.papermc.paper.command.subcommands.HeapDumpCommand;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.Locale;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import it.unimi.dsi.fastutil.Pair;
import java.util.Collections;
import java.util.Arrays;
import org.bukkit.Location;
import org.bukkit.command.CommandSender;
import java.util.Iterator;
import org.bukkit.plugin.PluginManager;
import java.util.List;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.Bukkit;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Set;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;
import org.bukkit.command.Command;

@DefaultQualifier(NonNull.class)
public final class PaperCommand extends Command
{
    static final String BASE_PERM = "bukkit.command.paper.";
    private static final Map<String, PaperSubcommand> SUBCOMMANDS;
    private static final Set<String> COMPLETABLE_SUBCOMMANDS;
    private static final Map<String, String> ALIASES;
    
    public PaperCommand(final String name) {
        super(name);
        this.description = "Paper related commands";
        this.usageMessage = "/paper [" + String.join(" | ", PaperCommand.SUBCOMMANDS.keySet());
        final List<String> permissions = new ArrayList<String>();
        permissions.add("bukkit.command.paper");
        permissions.addAll((Collection<? extends String>)PaperCommand.SUBCOMMANDS.keySet().stream().map(s -> "bukkit.command.paper." + s).toList());
        this.setPermission(String.join(";", permissions));
        final PluginManager pluginManager = Bukkit.getServer().getPluginManager();
        for (final String perm : permissions) {
            pluginManager.addPermission(new Permission(perm, PermissionDefault.OP));
        }
    }
    
    private static boolean testPermission(final CommandSender sender, final String permission) {
        if (sender.hasPermission("bukkit.command.paper." + permission) || sender.hasPermission("bukkit.command.paper")) {
            return true;
        }
        sender.sendMessage(Bukkit.permissionMessage());
        return false;
    }
    
    @Override
    public List<String> tabComplete(final CommandSender sender, final String alias, final String[] args, final Location location) throws IllegalArgumentException {
        if (args.length <= 1) {
            return CommandUtil.getListMatchingLast(sender, args, PaperCommand.COMPLETABLE_SUBCOMMANDS);
        }
        final Pair<String, PaperSubcommand> subCommand = resolveCommand(args[0]);
        if (subCommand != null) {
            return subCommand.second().tabComplete(sender, subCommand.first(), Arrays.copyOfRange(args, 1, args.length));
        }
        return Collections.emptyList();
    }
    
    @Override
    public boolean execute(final CommandSender sender, final String commandLabel, final String[] args) {
        if (!this.testPermission(sender)) {
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: " + this.usageMessage, (TextColor)NamedTextColor.RED));
            return false;
        }
        final Pair<String, PaperSubcommand> subCommand = resolveCommand(args[0]);
        if (subCommand == null) {
            sender.sendMessage(Component.text("Usage: " + this.usageMessage, (TextColor)NamedTextColor.RED));
            return false;
        }
        if (!testPermission(sender, subCommand.first())) {
            return true;
        }
        final String[] choppedArgs = Arrays.copyOfRange(args, 1, args.length);
        return subCommand.second().execute(sender, subCommand.first(), choppedArgs);
    }
    
    private static Pair<String, PaperSubcommand> resolveCommand(String label) {
        label = label.toLowerCase(Locale.ROOT);
        PaperSubcommand subCommand = PaperCommand.SUBCOMMANDS.get(label);
        if (subCommand == null) {
            final String command = PaperCommand.ALIASES.get(label);
            if (command != null) {
                label = command;
                subCommand = PaperCommand.SUBCOMMANDS.get(command);
            }
        }
        if (subCommand != null) {
            return Pair.of(label, subCommand);
        }
        return null;
    }
    
    static {
        SUBCOMMANDS = Util.make(() -> {
            final HashMap<Set<String>, HeapDumpCommand> commands = (HashMap<Set<String>, HeapDumpCommand>)new HashMap<Set<String>, DumpListenersCommand>();
            commands.put(Set.of("heap"), new HeapDumpCommand());
            commands.put(Set.of("entity"), new EntityCommand());
            commands.put(Set.of("reload"), new ReloadCommand());
            commands.put(Set.of("version"), new VersionCommand());
            commands.put(Set.of("dumpplugins"), new DumpPluginsCommand());
            commands.put(Set.of("syncloadinfo"), new SyncLoadInfoCommand());
            commands.put(Set.of("dumpitem"), new DumpItemCommand());
            commands.put(Set.of("mobcaps", "playermobcaps"), new MobcapsCommand());
            commands.put(Set.of("dumplisteners"), new DumpListenersCommand());
            FeatureHooks.registerPaperCommands((Map<Set<String>, PaperSubcommand>)commands);
            return (Map<Object, Object>)commands.entrySet().stream().flatMap(entry -> entry.getKey().stream().map(s -> Map.entry(s, (Object)entry.getValue()))).collect(Collectors.toMap((Function<? super Object, ?>)Map.Entry::getKey, (Function<? super Object, ?>)Map.Entry::getValue));
        });
        COMPLETABLE_SUBCOMMANDS = PaperCommand.SUBCOMMANDS.entrySet().stream().filter(entry -> entry.getValue().tabCompletes()).map((Function<? super Object, ?>)Map.Entry::getKey).collect((Collector<? super Object, ?, Set<String>>)Collectors.toSet());
        ALIASES = Util.make(() -> {
            final HashMap<String, Set<String>> aliases = new HashMap<String, Set<String>>();
            aliases.put("version", Set.of("ver"));
            return (Map<Object, Object>)aliases.entrySet().stream().flatMap(entry -> entry.getValue().stream().map(s -> Map.entry(s, (Object)entry.getKey()))).collect(Collectors.toMap((Function<? super Object, ?>)Map.Entry::getKey, (Function<? super Object, ?>)Map.Entry::getValue));
        });
    }
}
