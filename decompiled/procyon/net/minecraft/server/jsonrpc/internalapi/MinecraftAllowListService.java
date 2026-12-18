// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import net.minecraft.server.players.NameAndId;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.players.UserWhiteListEntry;
import java.util.Collection;

public interface MinecraftAllowListService
{
    Collection<UserWhiteListEntry> getEntries();
    
    boolean add(final UserWhiteListEntry p0, final ClientInfo p1);
    
    void clear(final ClientInfo p0);
    
    void remove(final NameAndId p0, final ClientInfo p1);
    
    void kickUnlistedPlayers(final ClientInfo p0);
}
