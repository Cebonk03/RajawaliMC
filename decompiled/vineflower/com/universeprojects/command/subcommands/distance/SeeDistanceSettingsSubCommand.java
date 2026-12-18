package com.universeprojects.command.subcommands.distance;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.universeprojects.command.util.CommandUtil;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.PrimaryLevelData;
import org.bukkit.Bukkit;
import org.bukkit.World;

public class SeeDistanceSettingsSubCommand {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher, LiteralCommandNode<CommandSourceStack> parent) {
      dispatcher.register(Commands.literal("universespigot").then(Commands.literal("seeDistanceSettings").executes(SeeDistanceSettingsSubCommand::execute)));
      dispatcher.register(Commands.literal("universespigot").then(Commands.literal("distanceSettings").executes(SeeDistanceSettingsSubCommand::execute)));
   }

   private static int execute(CommandContext<CommandSourceStack> context) {
      CommandSourceStack source = context.getSource();
      StringBuilder messageBuilder = new StringBuilder();
      boolean shouldAppendFirstMessage = false;

      for (World world : Bukkit.getWorlds()) {
         ServerLevel level = CommandUtil.getServerLevel(world);
         PrimaryLevelData primaryLevelData = level.serverLevelData;
         int viewDistance = primaryLevelData.getViewDistance();
         int simulationDistance = primaryLevelData.getSimulationDistance();
         if (viewDistance > 0 && viewDistance != level.spigotConfig.viewDistance
            || simulationDistance > 0 && simulationDistance != level.spigotConfig.simulationDistance) {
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

            String viewDistanceMessage = defaultViewDistance ? " (default)" : "";
            String simulationDistanceMessage = defaultSimulationDistance ? " (default)" : "";
            messageBuilder.append(world.getName())
               .append(" VD: ")
               .append(viewDistance)
               .append(viewDistanceMessage)
               .append(" SD: ")
               .append(simulationDistance)
               .append(simulationDistanceMessage)
               .append("\n");
         }
      }

      if (!shouldAppendFirstMessage) {
         messageBuilder.append("All worlds have a default view/simulation distance");
      }

      CommandUtil.sendMessage(source, messageBuilder.toString());
      return 1;
   }
}
