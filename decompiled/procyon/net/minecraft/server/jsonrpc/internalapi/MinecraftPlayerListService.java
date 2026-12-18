// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import net.minecraft.server.jsonrpc.methods.ClientInfo;
import java.util.concurrent.Executor;
import net.minecraft.util.Util;
import net.minecraft.server.players.NameAndId;
import java.util.concurrent.CompletableFuture;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import java.util.List;

public interface MinecraftPlayerListService
{
    List<ServerPlayer> getPlayers();
    
    ServerPlayer getPlayer(final UUID p0);
    
    default CompletableFuture<Optional<NameAndId>> getUser(final Optional<UUID> id, final Optional<String> name) {
        if (id.isPresent()) {
            final Optional<NameAndId> cachedUserById = this.getCachedUserById(id.get());
            return cachedUserById.isPresent() ? CompletableFuture.completedFuture(cachedUserById) : CompletableFuture.supplyAsync(() -> this.fetchUserById(id.get()), Util.nonCriticalIoPool());
        }
        return (CompletableFuture<Optional<NameAndId>>)(name.isPresent() ? CompletableFuture.supplyAsync(() -> this.fetchUserByName(name.get()), Util.nonCriticalIoPool()) : CompletableFuture.completedFuture(Optional.empty()));
    }
    
    Optional<NameAndId> fetchUserByName(final String p0);
    
    Optional<NameAndId> fetchUserById(final UUID p0);
    
    Optional<NameAndId> getCachedUserById(final UUID p0);
    
    Optional<ServerPlayer> getPlayer(final Optional<UUID> p0, final Optional<String> p1);
    
    List<ServerPlayer> getPlayersWithAddress(final String p0);
    
    ServerPlayer getPlayerByName(final String p0);
    
    void remove(final ServerPlayer p0, final ClientInfo p1);
}
