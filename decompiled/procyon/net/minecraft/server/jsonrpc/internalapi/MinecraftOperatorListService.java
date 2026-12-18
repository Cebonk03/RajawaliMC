// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.permissions.PermissionLevel;
import java.util.Optional;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.ServerOpListEntry;
import java.util.Collection;

public interface MinecraftOperatorListService
{
    Collection<ServerOpListEntry> getEntries();
    
    void op(final NameAndId p0, final Optional<PermissionLevel> p1, final Optional<Boolean> p2, final ClientInfo p3);
    
    void op(final NameAndId p0, final ClientInfo p1);
    
    void deop(final NameAndId p0, final ClientInfo p1);
    
    void clear(final ClientInfo p0);
}
