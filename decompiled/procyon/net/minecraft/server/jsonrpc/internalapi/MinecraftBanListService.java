// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import net.minecraft.server.players.IpBanListEntry;
import java.util.Collection;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.players.UserBanListEntry;

public interface MinecraftBanListService
{
    void addUserBan(final UserBanListEntry p0, final ClientInfo p1);
    
    void removeUserBan(final NameAndId p0, final ClientInfo p1);
    
    Collection<UserBanListEntry> getUserBanEntries();
    
    Collection<IpBanListEntry> getIpBanEntries();
    
    void addIpBan(final IpBanListEntry p0, final ClientInfo p1);
    
    void clearIpBans(final ClientInfo p0);
    
    void removeIpBan(final String p0, final ClientInfo p1);
    
    void clearUserBans(final ClientInfo p0);
}
