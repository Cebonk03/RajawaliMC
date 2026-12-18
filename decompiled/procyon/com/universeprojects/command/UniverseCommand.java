// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.command;

import com.mojang.brigadier.tree.LiteralCommandNode;
import com.mojang.brigadier.CommandDispatcher;
import com.universeprojects.command.subcommands.distance.SeeDistanceSettingsSubCommand;
import com.universeprojects.command.subcommands.distance.ResetDistanceSettingsSubCommand;
import com.universeprojects.command.subcommands.distance.SetSimulationDistanceSubCommand;
import com.universeprojects.command.subcommands.distance.SetViewDistanceSubCommand;
import com.universeprojects.command.subcommands.debug.DebugSchedulersSubCommand;
import com.universeprojects.command.subcommands.misc.SetSlotsSubCommand;
import com.universeprojects.command.subcommands.ReloadSubCommand;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.server.MinecraftServer;
import com.universeprojects.util.logcleaner.LogCleaner;

public class UniverseCommand
{
    public static void init() {
        registerCommand();
        LogCleaner.init();
    }
    
    private static void registerCommand() {
        final CommandDispatcher<CommandSourceStack> dispatcher = MinecraftServer.getServer().getCommands().getDispatcher();
        final LiteralCommandNode<CommandSourceStack> universeNode = Commands.literal("universespigot").requires(source -> source.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.universespigot")).build();
        dispatcher.getRoot().addChild(universeNode);
        dispatcher.getRoot().addChild(((LiteralArgumentBuilder)Commands.literal("universe").requires(source -> source.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.universespigot")).redirect(universeNode)).build());
        dispatcher.getRoot().addChild(((LiteralArgumentBuilder)Commands.literal("uspigot").requires(source -> source.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.universespigot")).redirect(universeNode)).build());
        ReloadSubCommand.register(dispatcher, universeNode);
        SetSlotsSubCommand.register(dispatcher, universeNode);
        DebugSchedulersSubCommand.register(dispatcher, universeNode);
        SetViewDistanceSubCommand.register(dispatcher, universeNode);
        SetSimulationDistanceSubCommand.register(dispatcher, universeNode);
        ResetDistanceSettingsSubCommand.register(dispatcher, universeNode);
        SeeDistanceSettingsSubCommand.register(dispatcher, universeNode);
    }
}
