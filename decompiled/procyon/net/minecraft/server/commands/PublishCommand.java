// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.Message;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.arguments.GameModeArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.world.level.GameType;
import net.minecraft.util.HttpUtil;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

public class PublishCommand
{
    private static final SimpleCommandExceptionType ERROR_FAILED;
    private static final DynamicCommandExceptionType ERROR_ALREADY_PUBLISHED;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("publish").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_OWNERS)).executes(commandContext -> publish(commandContext.getSource(), HttpUtil.getAvailablePort(), false, null)).then(Commands.argument("allowCommands", (ArgumentType<Object>)BoolArgumentType.bool()).executes(context -> publish(context.getSource(), HttpUtil.getAvailablePort(), BoolArgumentType.getBool(context, "allowCommands"), null)).then(Commands.argument("gamemode", (ArgumentType<Object>)GameModeArgument.gameMode()).executes(context -> publish(context.getSource(), HttpUtil.getAvailablePort(), BoolArgumentType.getBool(context, "allowCommands"), GameModeArgument.getGameMode(context, "gamemode"))).then(Commands.argument("port", (ArgumentType<Object>)IntegerArgumentType.integer(0, 65535)).executes(context -> publish(context.getSource(), IntegerArgumentType.getInteger(context, "port"), BoolArgumentType.getBool(context, "allowCommands"), GameModeArgument.getGameMode(context, "gamemode")))))));
    }
    
    private static int publish(final CommandSourceStack source, final int port, final boolean cheats, final GameType gameMode) throws CommandSyntaxException {
        if (source.getServer().isPublished()) {
            throw PublishCommand.ERROR_ALREADY_PUBLISHED.create(source.getServer().getPort());
        }
        if (!source.getServer().publishServer(gameMode, cheats, port)) {
            throw PublishCommand.ERROR_FAILED.create();
        }
        source.sendSuccess(() -> getSuccessMessage(port), true);
        return port;
    }
    
    public static MutableComponent getSuccessMessage(final int port) {
        final Component component = ComponentUtils.copyOnClickText(String.valueOf(port));
        return Component.translatable("commands.publish.started", component);
    }
    
    static {
        ERROR_FAILED = new SimpleCommandExceptionType(Component.translatable("commands.publish.failed"));
        ERROR_ALREADY_PUBLISHED = new DynamicCommandExceptionType(port -> Component.translatableEscape("commands.publish.alreadyPublished", port));
    }
}
