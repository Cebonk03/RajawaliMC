// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.commands;

import com.google.common.collect.ImmutableBiMap;
import com.mojang.logging.LogUtils;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.IOException;
import net.minecraft.network.chat.Component;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.chase.ChaseClient;
import net.minecraft.server.chase.ChaseServer;
import net.minecraft.world.level.Level;
import net.minecraft.resources.ResourceKey;
import com.google.common.collect.BiMap;
import org.slf4j.Logger;

public class ChaseCommand
{
    private static final Logger LOGGER;
    private static final String DEFAULT_CONNECT_HOST = "localhost";
    private static final String DEFAULT_BIND_ADDRESS = "0.0.0.0";
    private static final int DEFAULT_PORT = 10000;
    private static final int BROADCAST_INTERVAL_MS = 100;
    public static BiMap<String, ResourceKey<Level>> DIMENSION_NAMES;
    private static ChaseServer chaseServer;
    private static ChaseClient chaseClient;
    
    public static void register(final CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register((LiteralArgumentBuilder<CommandSourceStack>)Commands.literal("chase").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.literal("follow").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("host", (ArgumentType<Object>)StringArgumentType.string()).executes(context -> follow(context.getSource(), StringArgumentType.getString(context, "host"), 10000)).then(Commands.argument("port", (ArgumentType<Object>)IntegerArgumentType.integer(1, 65535)).executes(context -> follow(context.getSource(), StringArgumentType.getString(context, "host"), IntegerArgumentType.getInteger(context, "port"))))).executes(context -> follow(context.getSource(), "localhost", 10000))).then(Commands.literal("lead").then((ArgumentBuilder<CommandSourceStack, ?>)Commands.argument("bind_address", (ArgumentType<Object>)StringArgumentType.string()).executes(context -> lead(context.getSource(), StringArgumentType.getString(context, "bind_address"), 10000)).then(Commands.argument("port", (ArgumentType<Object>)IntegerArgumentType.integer(1024, 65535)).executes(context -> lead(context.getSource(), StringArgumentType.getString(context, "bind_address"), IntegerArgumentType.getInteger(context, "port"))))).executes(context -> lead(context.getSource(), "0.0.0.0", 10000))).then(Commands.literal("stop").executes(context -> stop(context.getSource()))));
    }
    
    private static int stop(final CommandSourceStack source) {
        if (ChaseCommand.chaseClient != null) {
            ChaseCommand.chaseClient.stop();
            source.sendSuccess(() -> Component.literal("You have now stopped chasing"), false);
            ChaseCommand.chaseClient = null;
        }
        if (ChaseCommand.chaseServer != null) {
            ChaseCommand.chaseServer.stop();
            source.sendSuccess(() -> Component.literal("You are no longer being chased"), false);
            ChaseCommand.chaseServer = null;
        }
        return 0;
    }
    
    private static boolean alreadyRunning(final CommandSourceStack source) {
        if (ChaseCommand.chaseServer != null) {
            source.sendFailure(Component.literal("Chase server is already running. Stop it using /chase stop"));
            return true;
        }
        if (ChaseCommand.chaseClient != null) {
            source.sendFailure(Component.literal("You are already chasing someone. Stop it using /chase stop"));
            return true;
        }
        return false;
    }
    
    private static int lead(final CommandSourceStack source, final String bindAddress, final int port) {
        if (alreadyRunning(source)) {
            return 0;
        }
        ChaseCommand.chaseServer = new ChaseServer(bindAddress, port, source.getServer().getPlayerList(), 100);
        try {
            ChaseCommand.chaseServer.start();
            source.sendSuccess(() -> Component.literal("Chase server is now running on port " + port + ". Clients can follow you using /chase follow <ip> <port>"), false);
        }
        catch (final IOException var4) {
            ChaseCommand.LOGGER.error("Failed to start chase server", var4);
            source.sendFailure(Component.literal("Failed to start chase server on port " + port));
            ChaseCommand.chaseServer = null;
        }
        return 0;
    }
    
    private static int follow(final CommandSourceStack source, final String host, final int port) {
        if (alreadyRunning(source)) {
            return 0;
        }
        (ChaseCommand.chaseClient = new ChaseClient(host, port, source.getServer())).start();
        source.sendSuccess(() -> Component.literal("You are now chasing " + host + ":" + port + ". If that server does '/chase lead' then you will automatically go to the same position. Use '/chase stop' to stop chasing."), false);
        return 0;
    }
    
    static {
        LOGGER = LogUtils.getLogger();
        ChaseCommand.DIMENSION_NAMES = ImmutableBiMap.of("o", Level.OVERWORLD, "n", Level.NETHER, "e", Level.END);
    }
}
