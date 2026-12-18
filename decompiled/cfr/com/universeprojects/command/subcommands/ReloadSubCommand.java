/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.command.subcommands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.universeprojects.command.util.CommandUtil;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.settings.SettingUpdater;
import com.universeprojects.util.PlayerPoseDimensions;
import java.io.File;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.MinecraftServer;

public class ReloadSubCommand {
    private static transient /* synthetic */ String anPxhYOiCJ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, LiteralCommandNode<CommandSourceStack> parent) {
        dispatcher.register((LiteralArgumentBuilder)Commands.literal("universespigot").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("reload").executes(ReloadSubCommand::execute)));
    }

    private static int execute(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        MinecraftServer console = MinecraftServer.getServer();
        UniverseConfig.init((File)console.options.valueOf("universe-settings"));
        SettingUpdater.runUpdate();
        PlayerPoseDimensions.reload();
        ++console.server.reloadCount;
        CommandUtil.sendMessage(source, "UniverseSpigot configuration has been reloaded.");
        return 1;
    }
}

