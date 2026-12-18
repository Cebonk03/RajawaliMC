/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.universeprojects.config.UniverseConfig;
import com.universeprojects.util.secureseed.Globals;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;

public class SeedCommand {
    private static transient /* synthetic */ String xRECpIOZOM = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, boolean isDedicatedServer) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("seed").requires(Commands.hasPermission(isDedicatedServer ? Commands.LEVEL_GAMEMASTERS : Commands.LEVEL_ALL))).executes(commandContext -> {
            long seed = ((CommandSourceStack)commandContext.getSource()).getLevel().getSeed();
            MutableComponent component = ComponentUtils.copyOnClickText(String.valueOf(seed));
            ((CommandSourceStack)commandContext.getSource()).sendSuccess(() -> Component.translatable("commands.seed.success", component), false);
            if (UniverseConfig.useSecureSeedLogic) {
                Globals.init(((CommandSourceStack)commandContext.getSource()).getLevel());
                ((CommandSourceStack)commandContext.getSource()).sendSuccess(() -> Component.translatable("Feature seed: %s", ComponentUtils.copyOnClickText(Globals.seedToString(Globals.WORLD_SEED))), false);
            }
            return (int)seed;
        }));
    }
}

