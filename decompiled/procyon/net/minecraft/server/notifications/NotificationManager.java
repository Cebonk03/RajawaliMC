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
import com.google.common.collect.Lists;
import java.util.List;

public class NotificationManager implements NotificationService
{
    private final List<NotificationService> notificationServices;
    
    public NotificationManager() {
        this.notificationServices = (List<NotificationService>)Lists.newArrayList();
    }
    
    public void registerService(final NotificationService service) {
        this.notificationServices.add(service);
    }
    
    @Override
    public void playerJoined(final ServerPlayer player) {
        this.notificationServices.forEach(notificationService -> notificationService.playerJoined(player));
    }
    
    @Override
    public void playerLeft(final ServerPlayer player) {
        this.notificationServices.forEach(notificationService -> notificationService.playerLeft(player));
    }
    
    @Override
    public void serverStarted() {
        this.notificationServices.forEach(NotificationService::serverStarted);
    }
    
    @Override
    public void serverShuttingDown() {
        this.notificationServices.forEach(NotificationService::serverShuttingDown);
    }
    
    @Override
    public void serverSaveStarted() {
        this.notificationServices.forEach(NotificationService::serverSaveStarted);
    }
    
    @Override
    public void serverSaveCompleted() {
        this.notificationServices.forEach(NotificationService::serverSaveCompleted);
    }
    
    @Override
    public void serverActivityOccured() {
        this.notificationServices.forEach(NotificationService::serverActivityOccured);
    }
    
    @Override
    public void playerOped(final ServerOpListEntry entry) {
        this.notificationServices.forEach(notificationService -> notificationService.playerOped(entry));
    }
    
    @Override
    public void playerDeoped(final ServerOpListEntry entry) {
        this.notificationServices.forEach(notificationService -> notificationService.playerDeoped(entry));
    }
    
    @Override
    public void playerAddedToAllowlist(final NameAndId nameAndId) {
        this.notificationServices.forEach(notificationService -> notificationService.playerAddedToAllowlist(nameAndId));
    }
    
    @Override
    public void playerRemovedFromAllowlist(final NameAndId nameAndId) {
        this.notificationServices.forEach(notificationService -> notificationService.playerRemovedFromAllowlist(nameAndId));
    }
    
    @Override
    public void ipBanned(final IpBanListEntry entry) {
        this.notificationServices.forEach(notificationService -> notificationService.ipBanned(entry));
    }
    
    @Override
    public void ipUnbanned(final String ip) {
        this.notificationServices.forEach(notificationService -> notificationService.ipUnbanned(ip));
    }
    
    @Override
    public void playerBanned(final UserBanListEntry entry) {
        this.notificationServices.forEach(notificationService -> notificationService.playerBanned(entry));
    }
    
    @Override
    public void playerUnbanned(final NameAndId nameAndId) {
        this.notificationServices.forEach(notificationService -> notificationService.playerUnbanned(nameAndId));
    }
    
    @Override
    public <T> void onGameRuleChanged(final ServerLevel level, final GameRule<T> rule, final T value) {
        level.getGameRules().dirty = true;
        this.notificationServices.forEach(notificationService -> notificationService.onGameRuleChanged(level, rule, value));
    }
    
    @Override
    public void statusHeartbeat() {
        this.notificationServices.forEach(NotificationService::statusHeartbeat);
    }
}
