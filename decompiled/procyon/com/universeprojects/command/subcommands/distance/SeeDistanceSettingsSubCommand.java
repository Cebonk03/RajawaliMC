// 
// Decompiled by Procyon v0.6.0
// 

package com.universeprojects.command.subcommands.distance;

import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.server.level.ServerLevel;
import java.util.Iterator;
import com.universeprojects.command.util.CommandUtil;
import org.bukkit.World;
import org.bukkit.Bukkit;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.LiteralCommandNode;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class SeeDistanceSettingsSubCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final LiteralCommandNode<CommandSourceStack> parent) {
        dispatcher.register(Commands.literal("universespigot").then(Commands.literal("seeDistanceSettings").executes(SeeDistanceSettingsSubCommand::execute)));
        dispatcher.register(Commands.literal("universespigot").then(Commands.literal("distanceSettings").executes(SeeDistanceSettingsSubCommand::execute)));
    }
    
    private static int execute(final CommandContext<CommandSourceStack> context) {
        final CommandSourceStack source = context.getSource();
        final StringBuilder messageBuilder = new StringBuilder();
        boolean shouldAppendFirstMessage = false;
        for (final World world : Bukkit.getWorlds()) {
            final ServerLevel level = CommandUtil.getServerLevel(world);
            final PrimaryLevelData primaryLevelData = level.serverLevelData;
            int viewDistance = primaryLevelData.getViewDistance();
            int simulationDistance = primaryLevelData.getSimulationDistance();
            if ((viewDistance > 0 && viewDistance != level.spigotConfig.viewDistance) || (simulationDistance > 0 && simulationDistance != level.spigotConfig.simulationDistance)) {
                if (!shouldAppendFirstMessage) {
                    messageBuilder.append("List of all worlds overriding view/simulation distance:\n");
                    shouldAppendFirstMessage = true;
                }
                boolean defaultViewDistance = false;
                boolean defaultSimulationDistance = false;
                if (viewDistance <= 0) {
                    viewDistance = level.spigotConfig.viewDistance;
                    defaultViewDistance = true;
                }
                if (simulationDistance <= 0) {
                    simulationDistance = level.spigotConfig.simulationDistance;
                    defaultSimulationDistance = true;
                }
                final String viewDistanceMessage = defaultViewDistance ? " (default)" : "";
                final String simulationDistanceMessage = defaultSimulationDistance ? " (default)" : "";
                messageBuilder.append(world.getName()).append(" VD: ").append(viewDistance).append(viewDistanceMessage).append(" SD: ").append(simulationDistance).append(simulationDistanceMessage).append("\n");
            }
        }
        if (!shouldAppendFirstMessage) {
            messageBuilder.append("All worlds have a default view/simulation distance");
        }
        CommandUtil.sendMessage(source, messageBuilder.toString());
        return 1;
    }
}
