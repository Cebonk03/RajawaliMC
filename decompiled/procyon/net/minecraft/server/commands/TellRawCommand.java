// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.Iterator;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.ComponentArgument;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class TellRawCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("tellraw").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).then(Commands.argument("message", (ArgumentType<Object>)ComponentArgument.textComponent(context)).executes(commandContext -> {
            int i = 0;
            EntityArgument.getPlayers(commandContext, "targets").iterator();
            final Iterator iterator;
            while (iterator.hasNext()) {
                final ServerPlayer serverPlayer = iterator.next();
                serverPlayer.sendSystemMessage(ComponentArgument.getResolvedComponent(commandContext, "message", serverPlayer), false);
                ++i;
            }
            return i;
        }))));
    }
}
