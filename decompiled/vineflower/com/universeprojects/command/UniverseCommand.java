package com.universeprojects.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.universeprojects.command.subcommands.ReloadSubCommand;
import com.universeprojects.command.subcommands.debug.DebugSchedulersSubCommand;
import com.universeprojects.command.subcommands.distance.ResetDistanceSettingsSubCommand;
import com.universeprojects.command.subcommands.distance.SeeDistanceSettingsSubCommand;
import com.universeprojects.command.subcommands.distance.SetSimulationDistanceSubCommand;
import com.universeprojects.command.subcommands.distance.SetViewDistanceSubCommand;
import com.universeprojects.command.subcommands.misc.SetSlotsSubCommand;
import com.universeprojects.util.logcleaner.LogCleaner;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.Permissions;

public class UniverseCommand {
   public static void init() {
      registerCommand();
      LogCleaner.init();
   }

   private static void registerCommand() {
      CommandDispatcher<CommandSourceStack> dispatcher = MinecraftServer.getServer().getCommands().getDispatcher();
      LiteralCommandNode<CommandSourceStack> universeNode = Commands.literal("universespigot")
         .requires(source -> source.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.universespigot"))
         .build();
      dispatcher.getRoot().addChild(universeNode);
      dispatcher.getRoot()
         .addChild(
            Commands.literal("universe")
               .requires(source -> source.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.universespigot"))
               .redirect(universeNode)
               .build()
         );
      dispatcher.getRoot()
         .addChild(
            Commands.literal("uspigot")
               .requires(source -> source.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.universespigot"))
               .redirect(universeNode)
               .build()
         );
      ReloadSubCommand.register(dispatcher, universeNode);
      SetSlotsSubCommand.register(dispatcher, universeNode);
      DebugSchedulersSubCommand.register(dispatcher, universeNode);
      SetViewDistanceSubCommand.register(dispatcher, universeNode);
      SetSimulationDistanceSubCommand.register(dispatcher, universeNode);
      ResetDistanceSettingsSubCommand.register(dispatcher, universeNode);
      SeeDistanceSettingsSubCommand.register(dispatcher, universeNode);
   }
}
