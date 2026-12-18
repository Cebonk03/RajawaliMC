/*
 * Decompiled with CFR 0.152.
 */
package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.Collection;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundClearDialogPacket;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.server.level.ServerPlayer;

public class DialogCommand {
    private static transient /* synthetic */ String kTuUReVSYK = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext) {
        dispatcher.register((LiteralArgumentBuilder)((LiteralArgumentBuilder)((LiteralArgumentBuilder)Commands.literal("dialog").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))).then(Commands.literal("show").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("targets", EntityArgument.players()).then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("dialog", ResourceOrIdArgument.dialog(buildContext)).executes(commandContext -> DialogCommand.showDialog((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"), ResourceOrIdArgument.getDialog(commandContext, "dialog"))))))).then(Commands.literal("clear").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("targets", EntityArgument.players()).executes(commandContext -> DialogCommand.clearDialog((CommandSourceStack)commandContext.getSource(), EntityArgument.getPlayers(commandContext, "targets"))))));
    }

    private static int showDialog(CommandSourceStack source, Collection<ServerPlayer> targets, Holder<Dialog> dialog) {
        for (ServerPlayer serverPlayer : targets) {
            serverPlayer.openDialog(dialog);
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.dialog.show.single", ((ServerPlayer)targets.iterator().next()).getDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.dialog.show.multiple", targets.size()), true);
        }
        return targets.size();
    }

    private static int clearDialog(CommandSourceStack source, Collection<ServerPlayer> targets) {
        for (ServerPlayer serverPlayer : targets) {
            serverPlayer.connection.send(ClientboundClearDialogPacket.INSTANCE);
        }
        if (targets.size() == 1) {
            source.sendSuccess(() -> Component.translatable("commands.dialog.clear.single", ((ServerPlayer)targets.iterator().next()).getDisplayName()), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.dialog.clear.multiple", targets.size()), true);
        }
        return targets.size();
    }
}

