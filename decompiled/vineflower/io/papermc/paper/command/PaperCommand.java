package io.papermc.paper.command;

import io.papermc.paper.FeatureHooks;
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
import java.util.Map.Entry;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.minecraft.util.Util;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.PluginManager;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.framework.qual.DefaultQualifier;

@DefaultQualifier(NonNull.class)
public final class PaperCommand extends Command {
   static final String BASE_PERM = "bukkit.command.paper.";
   private static final Map<String, PaperSubcommand> SUBCOMMANDS = Util.make(
      () -> {
         Map<Set<String>, PaperSubcommand> commands = new HashMap<>();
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
         return commands.entrySet()
            .stream()
            .flatMap(entry -> entry.getKey().stream().map(s -> Map.entry(s, entry.getValue())))
            .collect(Collectors.toMap(Entry::getKey, Entry::getValue));
      }
   );
   private static final Set<String> COMPLETABLE_SUBCOMMANDS = SUBCOMMANDS.entrySet()
      .stream()
      .filter(entry -> entry.getValue().tabCompletes())
      .map(Entry::getKey)
      .collect(Collectors.toSet());
   private static final Map<String, String> ALIASES = Util.make(
      () -> {
         Map<String, Set<String>> aliases = new HashMap<>();
         aliases.put("version", Set.of("ver"));
         return aliases.entrySet()
            .stream()
            .flatMap(entry -> entry.getValue().stream().map(s -> Map.entry(s, entry.getKey())))
            .collect(Collectors.toMap(Entry::getKey, Entry::getValue));
      }
   );

   public PaperCommand(String name) {
      super(name);
      this.description = "Paper related commands";
      this.usageMessage = "/paper [" + String.join(" | ", SUBCOMMANDS.keySet()) + "]";
      List<String> permissions = new ArrayList<>();
      permissions.add("bukkit.command.paper");
      permissions.addAll(SUBCOMMANDS.keySet().stream().map(s -> "bukkit.command.paper." + s).toList());
      this.setPermission(String.join(";", permissions));
      PluginManager pluginManager = Bukkit.getServer().getPluginManager();

      for (String perm : permissions) {
         pluginManager.addPermission(new Permission(perm, PermissionDefault.OP));
      }
   }

   private static boolean testPermission(CommandSender sender, String permission) {
      if (!sender.hasPermission("bukkit.command.paper." + permission) && !sender.hasPermission("bukkit.command.paper")) {
         sender.sendMessage(Bukkit.permissionMessage());
         return false;
      } else {
         return true;
      }
   }

   @Override
   public List<String> tabComplete(CommandSender sender, String alias, String[] args, Location location) throws IllegalArgumentException {
      if (args.length <= 1) {
         return CommandUtil.getListMatchingLast(sender, args, COMPLETABLE_SUBCOMMANDS);
      }

      Pair<String, PaperSubcommand> subCommand = resolveCommand(args[0]);
      return subCommand != null
         ? subCommand.second().tabComplete(sender, subCommand.first(), Arrays.copyOfRange(args, 1, args.length))
         : Collections.emptyList();
   }

   @Override
   public boolean execute(CommandSender sender, String commandLabel, String[] args) {
      if (!this.testPermission(sender)) {
         return true;
      }

      if (args.length == 0) {
         sender.sendMessage(Component.text("Usage: " + this.usageMessage, NamedTextColor.RED));
         return false;
      }

      Pair<String, PaperSubcommand> subCommand = resolveCommand(args[0]);
      if (subCommand == null) {
         sender.sendMessage(Component.text("Usage: " + this.usageMessage, NamedTextColor.RED));
         return false;
      }

      if (!testPermission(sender, subCommand.first())) {
         return true;
      }

      String[] choppedArgs = Arrays.copyOfRange(args, 1, args.length);
      return subCommand.second().execute(sender, subCommand.first(), choppedArgs);
   }

   private static Pair<String, PaperSubcommand> resolveCommand(String label) {
      label = label.toLowerCase(Locale.ROOT);
      PaperSubcommand subCommand = SUBCOMMANDS.get(label);
      if (subCommand == null) {
         String command = ALIASES.get(label);
         if (command != null) {
            label = command;
            subCommand = SUBCOMMANDS.get(command);
         }
      }

      return subCommand != null ? Pair.of(label, subCommand) : null;
   }
}
