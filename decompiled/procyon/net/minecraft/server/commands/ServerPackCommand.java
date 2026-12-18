// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.common.ClientboundResourcePackPopPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import net.minecraft.network.protocol.Packet;
import java.util.Optional;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.arguments.UuidArgument;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import java.util.function.Predicate;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;

public class ServerPackCommand
{
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("serverpack").requires((Predicate<CommandSourceStack>)Commands.hasPermission(Commands.LEVEL_GAMEMASTERS)).then(Commands.literal("push").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("url", (ArgumentType<Object>)StringArgumentType.string()).then(Commands.argument("uuid", (ArgumentType<Object>)UuidArgument.uuid()).then(Commands.argument("hash", (ArgumentType<Object>)StringArgumentType.word()).executes(commandContext -> pushPack(commandContext.getSource(), StringArgumentType.getString(commandContext, "url"), Optional.of(UuidArgument.getUuid(commandContext, "uuid")), Optional.of(StringArgumentType.getString(commandContext, "hash"))))).executes(commandContext -> pushPack(commandContext.getSource(), StringArgumentType.getString(commandContext, "url"), Optional.of(UuidArgument.getUuid(commandContext, "uuid")), Optional.empty()))).executes(commandContext -> pushPack(commandContext.getSource(), StringArgumentType.getString(commandContext, "url"), Optional.empty(), Optional.empty())))).then(Commands.literal("pop").then(Commands.argument("uuid", (ArgumentType<Object>)UuidArgument.uuid()).executes(commandContext -> popPack(commandContext.getSource(), UuidArgument.getUuid(commandContext, "uuid"))))));
    }
    
    private static void sendToAllConnections(final CommandSourceStack source, final Packet<?> packet) {
        source.getServer().getConnection().getConnections().forEach(connection -> connection.send(packet));
    }
    
    private static int pushPack(final CommandSourceStack source, final String url, final Optional<UUID> uuid, final Optional<String> hash) {
        final UUID uuid2 = uuid.orElseGet(() -> UUID.nameUUIDFromBytes(url.getBytes(StandardCharsets.UTF_8)));
        final String string = hash.orElse("");
        final ClientboundResourcePackPushPacket clientboundResourcePackPushPacket = new ClientboundResourcePackPushPacket(uuid2, url, string, false, null);
        sendToAllConnections(source, clientboundResourcePackPushPacket);
        return 0;
    }
    
    private static int popPack(final CommandSourceStack source, final UUID uuid) {
        final ClientboundResourcePackPopPacket clientboundResourcePackPopPacket = new ClientboundResourcePackPopPacket(Optional.of(uuid));
        sendToAllConnections(source, clientboundResourcePackPopPacket);
        return 0;
    }
}
