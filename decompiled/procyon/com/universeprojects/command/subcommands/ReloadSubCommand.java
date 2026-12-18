// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.command.subcommands;

import org.bukkit.craftbukkit.CraftServer;
import com.universeprojects.command.util.CommandUtil;
import com.universeprojects.util.PlayerPoseDimensions;
import com.universeprojects.settings.SettingUpdater;
import com.universeprojects.config.UniverseConfig;
import java.io.File;
import net.minecraft.server.MinecraftServer;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class ReloadSubCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final LiteralCommandNode<CommandSourceStack> parent) {
        dispatcher.register(Commands.literal("universespigot").then(Commands.literal("reload").executes(ReloadSubCommand::execute)));
    }
    
    private static int execute(final CommandContext<CommandSourceStack> context) {
        final CommandSourceStack source = context.getSource();
        final MinecraftServer console = MinecraftServer.getServer();
        UniverseConfig.init((File)console.options.valueOf("universe-settings"));
        SettingUpdater.runUpdate();
        PlayerPoseDimensions.reload();
        final CraftServer server = console.server;
        ++server.reloadCount;
        CommandUtil.sendMessage(source, "UniverseSpigot configuration has been reloaded.");
        return 1;
    }
}
