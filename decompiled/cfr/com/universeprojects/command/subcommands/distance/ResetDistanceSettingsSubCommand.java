/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.command.subcommands.distance;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.universeprojects.command.util.CommandUtil;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.World;

public class ResetDistanceSettingsSubCommand {
    private static transient /* synthetic */ String KEJOUvLRBQ = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, LiteralCommandNode<CommandSourceStack> parent) {
        dispatcher.register((LiteralArgumentBuilder)Commands.literal("universespigot").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("resetDistanceSettings").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("world", StringArgumentType.word()).executes(ResetDistanceSettingsSubCommand::execute))));
    }

    private static int execute(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String worldName = StringArgumentType.getString(context, "world");
        List<World> worlds = CommandUtil.getWorldsFromName(worldName);
        boolean shouldAnnounce = "*".equals(worldName);
        if (worlds.isEmpty()) {
            CommandUtil.sendError(source, "The world " + worldName + " does not exist.");
            return 0;
        }
        for (World world : worlds) {
            ServerLevel level = CommandUtil.getServerLevel(world);
            level.serverLevelData.setViewDistance(-1);
            level.serverLevelData.setSimulationDistance(-1);
            level.moonrise$getPlayerChunkLoader().setLoadDistance(level.spigotConfig.viewDistance);
            level.moonrise$getPlayerChunkLoader().setTickDistance(level.spigotConfig.simulationDistance);
            if (shouldAnnounce) continue;
            CommandUtil.sendMessage(source, "The world " + world.getName() + " view & simulation distance is now default.");
        }
        if (shouldAnnounce) {
            CommandUtil.sendMessage(source, "All worlds view & simulation distance is now default.");
        }
        return 1;
    }
}

