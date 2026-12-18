// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import net.minecraft.server.players.StoredUserEntry;
import net.minecraft.server.players.StoredUserList;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.players.UserWhiteListEntry;
import java.util.Collection;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.dedicated.DedicatedServer;

public class MinecraftAllowListServiceImpl implements MinecraftAllowListService
{
    private final DedicatedServer server;
    private final JsonRpcLogger jsonrpcLogger;
    
    public MinecraftAllowListServiceImpl(final DedicatedServer server, final JsonRpcLogger jsonrpcLogger) {
        this.server = server;
        this.jsonrpcLogger = jsonrpcLogger;
    }
    
    @Override
    public Collection<UserWhiteListEntry> getEntries() {
        return ((StoredUserList<K, UserWhiteListEntry>)this.server.getPlayerList().getWhiteList()).getEntries();
    }
    
    @Override
    public boolean add(final UserWhiteListEntry entry, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Add player '{}' to allowlist", ((StoredUserEntry<Object>)entry).getUser());
        return this.server.getPlayerList().getWhiteList().add(entry);
    }
    
    @Override
    public void clear(final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Clear allowlist", new Object[0]);
        this.server.getPlayerList().getWhiteList().clear();
    }
    
    @Override
    public void remove(final NameAndId nameAndId, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Remove player '{}' from allowlist", nameAndId);
        this.server.getPlayerList().getWhiteList().remove(nameAndId);
    }
    
    @Override
    public void kickUnlistedPlayers(final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Kick unlisted players", new Object[0]);
        this.server.kickUnlistedPlayers();
    }
}
