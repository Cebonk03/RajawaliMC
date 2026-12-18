/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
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
    private static transient /* synthetic */ String JuBbeNAXym = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void init() {
        UniverseCommand.registerCommand();
        LogCleaner.init();
    }

    private static void registerCommand() {
        CommandDispatcher<CommandSourceStack> dispatcher = MinecraftServer.getServer().getCommands().getDispatcher();
        CommandNode universeNode = ((LiteralArgumentBuilder)Commands.literal("universespigot").requires(source -> source.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.universespigot"))).build();
        dispatcher.getRoot().addChild(universeNode);
        dispatcher.getRoot().addChild(((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("universe").requires(source -> source.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.universespigot"))).redirect(universeNode)).build());
        dispatcher.getRoot().addChild(((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("uspigot").requires(source -> source.hasPermission(Permissions.COMMANDS_GAMEMASTER, "bukkit.command.universespigot"))).redirect(universeNode)).build());
        ReloadSubCommand.register(dispatcher, (LiteralCommandNode<CommandSourceStack>)universeNode);
        SetSlotsSubCommand.register(dispatcher, (LiteralCommandNode<CommandSourceStack>)universeNode);
        DebugSchedulersSubCommand.register(dispatcher, (LiteralCommandNode<CommandSourceStack>)universeNode);
        SetViewDistanceSubCommand.register(dispatcher, (LiteralCommandNode<CommandSourceStack>)universeNode);
        SetSimulationDistanceSubCommand.register(dispatcher, (LiteralCommandNode<CommandSourceStack>)universeNode);
        ResetDistanceSettingsSubCommand.register(dispatcher, (LiteralCommandNode<CommandSourceStack>)universeNode);
        SeeDistanceSettingsSubCommand.register(dispatcher, (LiteralCommandNode<CommandSourceStack>)universeNode);
    }
}

