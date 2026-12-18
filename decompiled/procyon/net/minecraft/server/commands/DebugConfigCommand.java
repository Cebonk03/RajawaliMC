// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import java.util.concurrent.CompletableFuture;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundShowDialogPacket;
import net.minecraft.server.dialog.Dialog;
import net.minecraft.core.Holder;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.PacketListener;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.network.Connection;
import java.util.HashSet;
import net.minecraft.server.MinecraftServer;
import net.minecraft.commands.arguments.ResourceOrIdArgument;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.UuidArgument;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import net.minecraft.commands.arguments.EntityArgument;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class DebugConfigCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher, final CommandBuildContext context) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("debugconfig").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_ADMINS)).then(Commands.literal("config").then(Commands.argument("target", (ArgumentType<Object>)EntityArgument.player()).executes(commandContext -> config(commandContext.getSource(), EntityArgument.getPlayer(commandContext, "target"))))).then(Commands.literal("unconfig").then(Commands.argument("target", (ArgumentType<Object>)UuidArgument.uuid()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(getUuidsInConfig(commandContext.getSource().getServer()), suggestionsBuilder)).executes(commandContext -> unconfig(commandContext.getSource(), UuidArgument.getUuid(commandContext, "target"))))).then(Commands.literal("dialog").then(Commands.argument("target", (ArgumentType<Object>)UuidArgument.uuid()).suggests((commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggest(getUuidsInConfig(commandContext.getSource().getServer()), suggestionsBuilder)).then(Commands.argument("dialog", (ArgumentType<Object>)ResourceOrIdArgument.dialog(context)).executes(commandContext -> showDialog(commandContext.getSource(), UuidArgument.getUuid(commandContext, "target"), ResourceOrIdArgument.getDialog(commandContext, "dialog")))))));
    }
    
    private static Iterable<String> getUuidsInConfig(final MinecraftServer server) {
        final Set<String> set = new HashSet<String>();
        for (final Connection connection : server.getConnection().getConnections()) {
            final PacketListener packetListener = connection.getPacketListener();
            if (packetListener instanceof final ServerConfigurationPacketListenerImpl serverConfigurationPacketListenerImpl) {
                set.add(serverConfigurationPacketListenerImpl.getOwner().id().toString());
            }
        }
        return set;
    }
    
    private static int config(final CommandSourceStack source, final ServerPlayer target) {
        final GameProfile gameProfile = target.getGameProfile();
        target.connection.switchToConfig();
        source.sendSuccess(() -> Component.literal("Switched player " + gameProfile.name() + "(" + String.valueOf(gameProfile.id()) + ") to config mode"), false);
        return 1;
    }
    
    private static ServerConfigurationPacketListenerImpl findConfigPlayer(final MinecraftServer server, final UUID target) {
        for (final Connection connection : server.getConnection().getConnections()) {
            final PacketListener packetListener = connection.getPacketListener();
            if (packetListener instanceof final ServerConfigurationPacketListenerImpl serverConfigurationPacketListenerImpl) {
                if (serverConfigurationPacketListenerImpl.getOwner().id().equals(target)) {
                    return serverConfigurationPacketListenerImpl;
                }
                continue;
            }
        }
        return null;
    }
    
    private static int unconfig(final CommandSourceStack source, final UUID target) {
        final ServerConfigurationPacketListenerImpl serverConfigurationPacketListenerImpl = findConfigPlayer(source.getServer(), target);
        if (serverConfigurationPacketListenerImpl != null) {
            serverConfigurationPacketListenerImpl.returnToWorld();
            return 1;
        }
        source.sendFailure(Component.literal("Can't find player to unconfig"));
        return 0;
    }
    
    private static int showDialog(final CommandSourceStack source, final UUID target, final Holder<Dialog> dialog) {
        final ServerConfigurationPacketListenerImpl serverConfigurationPacketListenerImpl = findConfigPlayer(source.getServer(), target);
        if (serverConfigurationPacketListenerImpl != null) {
            serverConfigurationPacketListenerImpl.send(new ClientboundShowDialogPacket(dialog));
            return 1;
        }
        source.sendFailure(Component.literal("Can't find player to talk to"));
        return 0;
    }
}
