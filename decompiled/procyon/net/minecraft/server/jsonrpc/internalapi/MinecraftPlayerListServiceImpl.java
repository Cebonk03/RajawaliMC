// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import com.mojang.authlib.yggdrasil.ProfileResult;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.players.NameAndId;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.jsonrpc.JsonRpcLogger;

public class MinecraftPlayerListServiceImpl implements MinecraftPlayerListService
{
    private final JsonRpcLogger jsonRpcLogger;
    private final DedicatedServer server;
    
    public MinecraftPlayerListServiceImpl(final DedicatedServer server, final JsonRpcLogger jsonRpcLogger) {
        this.jsonRpcLogger = jsonRpcLogger;
        this.server = server;
    }
    
    @Override
    public List<ServerPlayer> getPlayers() {
        return this.server.getPlayerList().getPlayers();
    }
    
    @Override
    public ServerPlayer getPlayer(final UUID id) {
        return this.server.getPlayerList().getPlayer(id);
    }
    
    @Override
    public Optional<NameAndId> fetchUserByName(final String name) {
        return this.server.services().nameToIdCache().get(name);
    }
    
    @Override
    public Optional<NameAndId> fetchUserById(final UUID id) {
        return Optional.ofNullable(this.server.services().sessionService().fetchProfile(id, true)).map(profileResult -> new NameAndId(profileResult.profile()));
    }
    
    @Override
    public Optional<NameAndId> getCachedUserById(final UUID id) {
        return this.server.services().nameToIdCache().get(id);
    }
    
    @Override
    public Optional<ServerPlayer> getPlayer(final Optional<UUID> id, final Optional<String> name) {
        if (id.isPresent()) {
            return Optional.ofNullable(this.server.getPlayerList().getPlayer(id.get()));
        }
        return name.isPresent() ? Optional.ofNullable(this.server.getPlayerList().getPlayerByName(name.get())) : Optional.empty();
    }
    
    @Override
    public List<ServerPlayer> getPlayersWithAddress(final String address) {
        return this.server.getPlayerList().getPlayersWithAddress(address);
    }
    
    @Override
    public void remove(final ServerPlayer player, final ClientInfo client) {
        this.server.getPlayerList().remove(player);
        this.jsonRpcLogger.log(client, "Remove player '{}'", player.getPlainTextName());
    }
    
    @Override
    public ServerPlayer getPlayerByName(final String name) {
        return this.server.getPlayerList().getPlayerByName(name);
    }
}
