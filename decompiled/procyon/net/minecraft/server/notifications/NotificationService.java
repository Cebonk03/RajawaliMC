// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.notifications;

import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.server.players.IpBanListEntry;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.server.level.ServerPlayer;

public interface NotificationService
{
    void playerJoined(final ServerPlayer p0);
    
    void playerLeft(final ServerPlayer p0);
    
    void serverStarted();
    
    void serverShuttingDown();
    
    void serverSaveStarted();
    
    void serverSaveCompleted();
    
    void serverActivityOccured();
    
    void playerOped(final ServerOpListEntry p0);
    
    void playerDeoped(final ServerOpListEntry p0);
    
    void playerAddedToAllowlist(final NameAndId p0);
    
    void playerRemovedFromAllowlist(final NameAndId p0);
    
    void ipBanned(final IpBanListEntry p0);
    
    void ipUnbanned(final String p0);
    
    void playerBanned(final UserBanListEntry p0);
    
    void playerUnbanned(final NameAndId p0);
    
     <T> void onGameRuleChanged(final ServerLevel p0, final GameRule<T> p1, final T p2);
    
    void statusHeartbeat();
}
