// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import java.util.Iterator;
import java.util.List;
import java.util.function.Function;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import java.util.Collection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.dedicated.DedicatedServer;

public class MinecraftServerStateServiceImpl implements MinecraftServerStateService
{
    private final DedicatedServer server;
    private final JsonRpcLogger jsonrpcLogger;
    
    public MinecraftServerStateServiceImpl(final DedicatedServer server, final JsonRpcLogger jsonrpcLogger) {
        this.server = server;
        this.jsonrpcLogger = jsonrpcLogger;
    }
    
    @Override
    public boolean isReady() {
        return this.server.isReady();
    }
    
    @Override
    public boolean saveEverything(final boolean suppressLogs, final boolean flush, final boolean force, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Save everything. SuppressLogs: {}, flush: {}, force: {}", suppressLogs, flush, force);
        return this.server.saveEverything(suppressLogs, flush, force);
    }
    
    @Override
    public void halt(final boolean waitForShutdown, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Halt server. WaitForShutdown: {}", waitForShutdown);
        this.server.halt(waitForShutdown);
    }
    
    @Override
    public void sendSystemMessage(final Component message, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Send system message: '{}'", message.getString());
        this.server.sendSystemMessage(message);
    }
    
    @Override
    public void sendSystemMessage(final Component message, final boolean overlay, final Collection<ServerPlayer> players, final ClientInfo client) {
        final List<String> list = players.stream().map((Function<? super ServerPlayer, ? extends String>)Player::getPlainTextName).toList();
        this.jsonrpcLogger.log(client, "Send system message to '{}' players (overlay: {}): '{}'", list.size(), overlay, message.getString());
        for (final ServerPlayer serverPlayer : players) {
            if (overlay) {
                serverPlayer.sendSystemMessage(message, true);
            }
            else {
                serverPlayer.sendSystemMessage(message);
            }
        }
    }
    
    @Override
    public void broadcastSystemMessage(final Component message, final boolean overlay, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Broadcast system message (overlay: {}): '{}'", overlay, message.getString());
        for (final ServerPlayer serverPlayer : this.server.getPlayerList().getPlayers()) {
            if (overlay) {
                serverPlayer.sendSystemMessage(message, true);
            }
            else {
                serverPlayer.sendSystemMessage(message);
            }
        }
    }
}
