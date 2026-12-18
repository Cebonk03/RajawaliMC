// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import net.minecraft.server.players.StoredUserEntry;
import net.minecraft.server.players.StoredUserList;
import net.minecraft.server.players.IpBanListEntry;
import java.util.Collection;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.MinecraftServer;

public class MinecraftBanListServiceImpl implements MinecraftBanListService
{
    private final MinecraftServer server;
    private final JsonRpcLogger jsonrpcLogger;
    
    public MinecraftBanListServiceImpl(final MinecraftServer server, final JsonRpcLogger jsonrpcLogger) {
        this.server = server;
        this.jsonrpcLogger = jsonrpcLogger;
    }
    
    @Override
    public void addUserBan(final UserBanListEntry entry, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Add player '{}' to banlist. Reason: '{}'", entry.getDisplayName(), entry.getReasonMessage().getString());
        this.server.getPlayerList().getBans().add(entry);
    }
    
    @Override
    public void removeUserBan(final NameAndId nameAndId, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Remove player '{}' from banlist", nameAndId);
        this.server.getPlayerList().getBans().remove(nameAndId);
    }
    
    @Override
    public void clearUserBans(final ClientInfo client) {
        this.server.getPlayerList().getBans().clear();
    }
    
    @Override
    public Collection<UserBanListEntry> getUserBanEntries() {
        return ((StoredUserList<K, UserBanListEntry>)this.server.getPlayerList().getBans()).getEntries();
    }
    
    @Override
    public Collection<IpBanListEntry> getIpBanEntries() {
        return ((StoredUserList<K, IpBanListEntry>)this.server.getPlayerList().getIpBans()).getEntries();
    }
    
    @Override
    public void addIpBan(final IpBanListEntry entry, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Add ip '{}' to ban list", ((StoredUserEntry<Object>)entry).getUser());
        this.server.getPlayerList().getIpBans().add(entry);
    }
    
    @Override
    public void clearIpBans(final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Clear ip ban list", new Object[0]);
        this.server.getPlayerList().getIpBans().clear();
    }
    
    @Override
    public void removeIpBan(final String ip, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Remove ip '{}' from ban list", ip);
        this.server.getPlayerList().getIpBans().remove(ip);
    }
}
