// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.command.subcommands.distance;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.server.level.ServerLevel;
import java.util.Iterator;
import org.bukkit.World;
import java.util.List;
import com.universeprojects.command.util.CommandUtil;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class SetSimulationDistanceSubCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final LiteralCommandNode<CommandSourceStack> parent) {
        dispatcher.register(Commands.literal("universespigot").then(Commands.literal("setSimulationDistance").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("distance", (ArgumentType<Object>)IntegerArgumentType.integer(1)).executes(context -> execute(context, null)).then(Commands.argument("world", (ArgumentType<Object>)StringArgumentType.word()).executes(context -> execute(context, StringArgumentType.getString(context, "world")))))));
    }
    
    private static int execute(final CommandContext<CommandSourceStack> context, final String worldName) {
        final CommandSourceStack source = context.getSource();
        final int distance = IntegerArgumentType.getInteger(context, "distance");
        boolean shouldAnnounce = false;
        List<World> worlds;
        if (worldName != null) {
            worlds = CommandUtil.getWorldsFromName(worldName);
            shouldAnnounce = "*".equals(worldName);
            if (worlds.isEmpty()) {
                CommandUtil.sendError(source, "The world " + worldName + " does not exist.");
                return 0;
            }
        }
        else {
            final World playerWorld = CommandUtil.getPlayerWorld(source);
            if (playerWorld == null) {
                CommandUtil.sendError(source, "Console needs to specify a world name. Usage: /universespigot setSimulationDistance <value> <worldName>");
                return 0;
            }
            worlds = List.of(playerWorld);
        }
        for (World world : worlds) {
            final ServerLevel level = CommandUtil.getServerLevel(world);
            final int actualDistance = CommandUtil.parseDistance(String.valueOf(distance), level.moonrise$getPlayerChunkLoader().getAPITickDistance());
            level.serverLevelData.setSimulationDistance(actualDistance);
            level.moonrise$getPlayerChunkLoader().setTickDistance(actualDistance);
            if (!shouldAnnounce) {
                CommandUtil.sendMessage(source, "The world " + world.getName() + " simulation distance is now " + actualDistance);
            }
        }
        if (shouldAnnounce) {
            CommandUtil.sendMessage(source, "Changed simulation distance of all worlds to " + distance);
        }
        return 1;
    }
}
