// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.context.CommandContext;
import com.universeprojects.util.secureseed.Globals;
import com.universeprojects.config.UniverseConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class SeedCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final boolean isDedicatedServer) {
        dispatcher.register(Commands.literal("seed").requires((Predicate<CommandSourceStack>)Commands.hasPermission(isDedicatedServer ? Commands.LEVEL_GAMEMASTERS : Commands.LEVEL_ALL)).executes(commandContext -> {
            final long seed = commandContext.getSource().getLevel().getSeed();
            final Component component = ComponentUtils.copyOnClickText(String.valueOf(seed));
            commandContext.getSource().sendSuccess(() -> Component.translatable("commands.seed.success", component), false);
            if (UniverseConfig.useSecureSeedLogic) {
                Globals.init(commandContext.getSource().getLevel());
                commandContext.getSource().sendSuccess(() -> Component.translatable("Feature seed: %s", ComponentUtils.copyOnClickText(Globals.seedToString(Globals.WORLD_SEED))), false);
            }
            return (int)seed;
        }));
    }
}
