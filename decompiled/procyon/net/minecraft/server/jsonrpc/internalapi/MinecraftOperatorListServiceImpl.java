// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import net.minecraft.server.players.StoredUserList;
import java.util.function.Function;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.permissions.PermissionLevel;
import java.util.Optional;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.ServerOpListEntry;
import java.util.Collection;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.MinecraftServer;

public class MinecraftOperatorListServiceImpl implements MinecraftOperatorListService
{
    private final MinecraftServer minecraftServer;
    private final JsonRpcLogger jsonrpcLogger;
    
    public MinecraftOperatorListServiceImpl(final MinecraftServer minecraftServer, final JsonRpcLogger jsonrpcLogger) {
        this.minecraftServer = minecraftServer;
        this.jsonrpcLogger = jsonrpcLogger;
    }
    
    @Override
    public Collection<ServerOpListEntry> getEntries() {
        return ((StoredUserList<K, ServerOpListEntry>)this.minecraftServer.getPlayerList().getOps()).getEntries();
    }
    
    @Override
    public void op(final NameAndId nameAndId, final Optional<PermissionLevel> level, final Optional<Boolean> bypassesPlayerLimit, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Op '{}'", nameAndId);
        this.minecraftServer.getPlayerList().op(nameAndId, level.map((Function<? super PermissionLevel, ? extends LevelBasedPermissionSet>)LevelBasedPermissionSet::forLevel), bypassesPlayerLimit);
    }
    
    @Override
    public void op(final NameAndId nameAndId, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Op '{}'", nameAndId);
        this.minecraftServer.getPlayerList().op(nameAndId);
    }
    
    @Override
    public void deop(final NameAndId nameAndId, final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Deop '{}'", nameAndId);
        this.minecraftServer.getPlayerList().deop(nameAndId);
    }
    
    @Override
    public void clear(final ClientInfo client) {
        this.jsonrpcLogger.log(client, "Clear operator list", new Object[0]);
        this.minecraftServer.getPlayerList().getOps().clear();
    }
}
