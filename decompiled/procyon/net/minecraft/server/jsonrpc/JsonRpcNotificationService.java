// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc;

import net.minecraft.server.jsonrpc.methods.ServerStateService;
import net.minecraft.server.jsonrpc.methods.GameRulesService;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.jsonrpc.methods.BanlistService;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.server.jsonrpc.methods.IpBanlistService;
import net.minecraft.server.players.IpBanListEntry;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.jsonrpc.methods.OperatorService;
import net.minecraft.server.players.ServerOpListEntry;
import net.minecraft.core.Holder;
import net.minecraft.server.jsonrpc.api.PlayerDto;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.notifications.NotificationService;

public class JsonRpcNotificationService implements NotificationService
{
    private final ManagementServer managementServer;
    private final MinecraftApi minecraftApi;
    
    public JsonRpcNotificationService(final MinecraftApi minecraftApi, final ManagementServer managementServer) {
        this.minecraftApi = minecraftApi;
        this.managementServer = managementServer;
    }
    
    @Override
    public void playerJoined(final ServerPlayer player) {
        this.broadcastNotification(OutgoingRpcMethods.PLAYER_JOINED, PlayerDto.from(player));
    }
    
    @Override
    public void playerLeft(final ServerPlayer player) {
        this.broadcastNotification(OutgoingRpcMethods.PLAYER_LEFT, PlayerDto.from(player));
    }
    
    @Override
    public void serverStarted() {
        this.broadcastNotification(OutgoingRpcMethods.SERVER_STARTED);
    }
    
    @Override
    public void serverShuttingDown() {
        this.broadcastNotification(OutgoingRpcMethods.SERVER_SHUTTING_DOWN);
    }
    
    @Override
    public void serverSaveStarted() {
        this.broadcastNotification(OutgoingRpcMethods.SERVER_SAVE_STARTED);
    }
    
    @Override
    public void serverSaveCompleted() {
        this.broadcastNotification(OutgoingRpcMethods.SERVER_SAVE_COMPLETED);
    }
    
    @Override
    public void serverActivityOccured() {
        this.broadcastNotification(OutgoingRpcMethods.SERVER_ACTIVITY_OCCURRED);
    }
    
    @Override
    public void playerOped(final ServerOpListEntry entry) {
        this.broadcastNotification(OutgoingRpcMethods.PLAYER_OPED, OperatorService.OperatorDto.from(entry));
    }
    
    @Override
    public void playerDeoped(final ServerOpListEntry entry) {
        this.broadcastNotification(OutgoingRpcMethods.PLAYER_DEOPED, OperatorService.OperatorDto.from(entry));
    }
    
    @Override
    public void playerAddedToAllowlist(final NameAndId nameAndId) {
        this.broadcastNotification(OutgoingRpcMethods.PLAYER_ADDED_TO_ALLOWLIST, PlayerDto.from(nameAndId));
    }
    
    @Override
    public void playerRemovedFromAllowlist(final NameAndId nameAndId) {
        this.broadcastNotification(OutgoingRpcMethods.PLAYER_REMOVED_FROM_ALLOWLIST, PlayerDto.from(nameAndId));
    }
    
    @Override
    public void ipBanned(final IpBanListEntry entry) {
        this.broadcastNotification(OutgoingRpcMethods.IP_BANNED, IpBanlistService.IpBanDto.from(entry));
    }
    
    @Override
    public void ipUnbanned(final String ip) {
        this.broadcastNotification(OutgoingRpcMethods.IP_UNBANNED, ip);
    }
    
    @Override
    public void playerBanned(final UserBanListEntry entry) {
        this.broadcastNotification(OutgoingRpcMethods.PLAYER_BANNED, BanlistService.UserBanDto.from(entry));
    }
    
    @Override
    public void playerUnbanned(final NameAndId nameAndId) {
        this.broadcastNotification(OutgoingRpcMethods.PLAYER_UNBANNED, PlayerDto.from(nameAndId));
    }
    
    @Override
    public <T> void onGameRuleChanged(final ServerLevel level, final GameRule<T> rule, final T value) {
        if (level != level.getServer().overworld()) {
            return;
        }
        this.broadcastNotification((Holder.Reference<? extends OutgoingRpcMethod<GameRulesService.GameRuleUpdate<T>, ?>>)OutgoingRpcMethods.GAMERULE_CHANGED, GameRulesService.getTypedRule(this.minecraftApi, rule, value));
    }
    
    @Override
    public void statusHeartbeat() {
        this.broadcastNotification(OutgoingRpcMethods.STATUS_HEARTBEAT, ServerStateService.status(this.minecraftApi));
    }
    
    private void broadcastNotification(final Holder.Reference<? extends OutgoingRpcMethod<Void, ?>> method) {
        this.managementServer.forEachConnection(connection -> connection.sendNotification(method));
    }
    
    private <Params> void broadcastNotification(final Holder.Reference<? extends OutgoingRpcMethod<Params, ?>> method, final Params params) {
        this.managementServer.forEachConnection(connection -> connection.sendNotification(method, params));
    }
}
