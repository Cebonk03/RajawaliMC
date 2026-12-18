// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.command.subcommands.distance;

import net.minecraft.server.level.ServerLevel;
import java.util.Iterator;
import java.util.List;
import org.bukkit.World;
import com.universeprojects.command.util.CommandUtil;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class ResetDistanceSettingsSubCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final LiteralCommandNode<CommandSourceStack> parent) {
        dispatcher.register(Commands.literal("universespigot").then(Commands.literal("resetDistanceSettings").then(Commands.argument("world", (ArgumentType<Object>)StringArgumentType.word()).executes(ResetDistanceSettingsSubCommand::execute))));
    }
    
    private static int execute(final CommandContext<CommandSourceStack> context) {
        final CommandSourceStack source = context.getSource();
        final String worldName = StringArgumentType.getString(context, "world");
        final List<World> worlds = CommandUtil.getWorldsFromName(worldName);
        final boolean shouldAnnounce = "*".equals(worldName);
        if (worlds.isEmpty()) {
            CommandUtil.sendError(source, "The world " + worldName + " does not exist.");
            return 0;
        }
        for (World world : worlds) {
            final ServerLevel level = CommandUtil.getServerLevel(world);
            level.serverLevelData.setViewDistance(-1);
            level.serverLevelData.setSimulationDistance(-1);
            level.moonrise$getPlayerChunkLoader().setLoadDistance(level.spigotConfig.viewDistance);
            level.moonrise$getPlayerChunkLoader().setTickDistance(level.spigotConfig.simulationDistance);
            if (!shouldAnnounce) {
                CommandUtil.sendMessage(source, "The world " + world.getName() + " view & simulation distance is now default.");
            }
        }
        if (shouldAnnounce) {
            CommandUtil.sendMessage(source, "All worlds view & simulation distance is now default.");
        }
        return 1;
    }
}
