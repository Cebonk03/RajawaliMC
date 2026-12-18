package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.secureseed.Globals;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;

public class SeedCommand {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher, boolean isDedicatedServer) {
      dispatcher.register(
         Commands.literal("seed")
            .requires(Commands.hasPermission(isDedicatedServer ? Commands.LEVEL_GAMEMASTERS : Commands.LEVEL_ALL))
            .executes(
               commandContext -> {
                  long seed = commandContext.getSource().getLevel().getSeed();
                  Component component = ComponentUtils.copyOnClickText(String.valueOf(seed));
                  commandContext.getSource().sendSuccess(() -> Component.translatable("commands.seed.success", component), false);
                  if (UniverseConfig.useSecureSeedLogic) {
                     Globals.init(commandContext.getSource().getLevel());
                     commandContext.getSource()
                        .sendSuccess(
                           () -> Component.translatable("Feature seed: %s", ComponentUtils.copyOnClickText(Globals.seedToString(Globals.WORLD_SEED))), false
                        );
                  }

                  return (int)seed;
               }
            )
      );
   }
}
