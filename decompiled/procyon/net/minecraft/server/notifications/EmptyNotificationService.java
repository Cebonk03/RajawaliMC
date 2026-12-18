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

public class EmptyNotificationService implements NotificationService
{
    @Override
    public void playerJoined(final ServerPlayer player) {
    }
    
    @Override
    public void playerLeft(final ServerPlayer player) {
    }
    
    @Override
    public void serverStarted() {
    }
    
    @Override
    public void serverShuttingDown() {
    }
    
    @Override
    public void serverSaveStarted() {
    }
    
    @Override
    public void serverSaveCompleted() {
    }
    
    @Override
    public void serverActivityOccured() {
    }
    
    @Override
    public void playerOped(final ServerOpListEntry entry) {
    }
    
    @Override
    public void playerDeoped(final ServerOpListEntry entry) {
    }
    
    @Override
    public void playerAddedToAllowlist(final NameAndId nameAndId) {
    }
    
    @Override
    public void playerRemovedFromAllowlist(final NameAndId nameAndId) {
    }
    
    @Override
    public void ipBanned(final IpBanListEntry entry) {
    }
    
    @Override
    public void ipUnbanned(final String ip) {
    }
    
    @Override
    public void playerBanned(final UserBanListEntry entry) {
    }
    
    @Override
    public void playerUnbanned(final NameAndId nameAndId) {
    }
    
    @Override
    public <T> void onGameRuleChanged(final ServerLevel level, final GameRule<T> rule, final T value) {
    }
    
    @Override
    public void statusHeartbeat() {
    }
}
