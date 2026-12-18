/*
 * Decompiled with CFR 0.152.
 */
package com.universeprojects.command.subcommands.distance;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.universeprojects.command.util.CommandUtil;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.World;

public class SetViewDistanceSubCommand {
    private static transient /* synthetic */ String PpOGdinEaz = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, LiteralCommandNode<CommandSourceStack> parent) {
        dispatcher.register((LiteralArgumentBuilder)Commands.literal("universespigot").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("setViewDistance").then((ArgumentBuilder<CommandSourceStack, ?>)((RequiredArgumentBuilder)Commands.argument("distance", IntegerArgumentType.integer(1)).executes(context -> SetViewDistanceSubCommand.execute(context, null))).then(Commands.argument("world", StringArgumentType.word()).executes(context -> SetViewDistanceSubCommand.execute(context, StringArgumentType.getString(context, "world")))))));
    }

    private static int execute(CommandContext<CommandSourceStack> context, String worldName) {
        List<World> worlds;
        CommandSourceStack source = context.getSource();
        int distance = IntegerArgumentType.getInteger(context, "distance");
        boolean shouldAnnounce = false;
        if (worldName != null) {
            worlds = CommandUtil.getWorldsFromName(worldName);
            shouldAnnounce = "*".equals(worldName);
            if (worlds.isEmpty()) {
                CommandUtil.sendError(source, "The world " + worldName + " does not exist.");
                return 0;
            }
        } else {
            World playerWorld = CommandUtil.getPlayerWorld(source);
            if (playerWorld == null) {
                CommandUtil.sendError(source, "Console needs to specify a world name. Usage: /universespigot setViewDistance <value> <worldName>");
                return 0;
            }
            worlds = List.of(playerWorld);
        }
        for (World world : worlds) {
            ServerLevel level = CommandUtil.getServerLevel(world);
            int actualDistance = CommandUtil.parseDistance(String.valueOf(distance), level.moonrise$getPlayerChunkLoader().getAPIViewDistance());
            int oldSimulationDistance = level.moonrise$getPlayerChunkLoader().getAPITickDistance();
            level.serverLevelData.setViewDistance(actualDistance);
            level.chunkSource.chunkMap.setServerViewDistance(actualDistance);
            level.moonrise$getPlayerChunkLoader().setTickDistance(oldSimulationDistance);
            if (shouldAnnounce) continue;
            CommandUtil.sendMessage(source, "The world " + world.getName() + " view distance is now " + actualDistance);
        }
        if (shouldAnnounce) {
            CommandUtil.sendMessage(source, "Changed view distance of all worlds to " + distance);
        }
        return 1;
    }
}

