// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundClearDialogPacket;
import java.util.Iterator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class DialogCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext buildContext) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("dialog").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("show").then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).then(Commands.argument("dialog", (ArgumentType<Object>)ResourceOrIdArgument.dialog(buildContext)).executes(commandContext -> showDialog(commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), ResourceOrIdArgument.getDialog(commandContext, "dialog")))))).then(Commands.literal("clear").then(Commands.argument("targets", (ArgumentType<Object>)EntityArgument.players()).executes(commandContext -> clearDialog(commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"))))));
    }
    
    private static int showDialog(final CommandSourceStack source, final Collection<ServerPlayer> targets, final Holder<Dialog> dialog) {
        for (final ServerPlayer serverPlayer : targets) {
            serverPlayer.openDialog(dialog);
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.dialog.show.single", targets.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.dialog.show.multiple", targets.size()), true);
        }
        return targets.size();
    }
    
    private static int clearDialog(final CommandSourceStack source, final Collection<ServerPlayer> targets) {
        for (final ServerPlayer serverPlayer : targets) {
            serverPlayer.connection.send(ClientboundClearDialogPacket.INSTANCE);
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.dialog.clear.single", targets.iterator().next().getDisplayName()), true);
        }
        else {
            source.sendSuccess(() -> Component.translatable("commands.dialog.clear.multiple", targets.size()), true);
        }
        return targets.size();
    }
}
