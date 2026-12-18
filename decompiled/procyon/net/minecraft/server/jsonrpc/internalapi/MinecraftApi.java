// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.dedicated.DedicatedServer;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.server.notifications.NotificationManager;

public class MinecraftApi
{
    private final NotificationManager notificationManager;
    private final MinecraftAllowListService allowListService;
    private final MinecraftBanListService banListService;
    private final MinecraftPlayerListService minecraftPlayerListService;
    private final MinecraftGameRuleService gameRuleService;
    private final MinecraftOperatorListService minecraftOperatorListService;
    private final MinecraftServerSettingsService minecraftServerSettingsService;
    private final MinecraftServerStateService minecraftServerStateService;
    private final MinecraftExecutorService executorService;
    
    public MinecraftApi(final NotificationManager notificationManager, final MinecraftAllowListService allowListService, final MinecraftBanListService banListService, final MinecraftPlayerListService minecraftPlayerListService, final MinecraftGameRuleService gameRuleService, final MinecraftOperatorListService minecraftOperatorListService, final MinecraftServerSettingsService minecraftServerSettingsService, final MinecraftServerStateService minecraftServerStateService, final MinecraftExecutorService executorService) {
        this.notificationManager = notificationManager;
        this.allowListService = allowListService;
        this.banListService = banListService;
        this.minecraftPlayerListService = minecraftPlayerListService;
        this.gameRuleService = gameRuleService;
        this.minecraftOperatorListService = minecraftOperatorListService;
        this.minecraftServerSettingsService = minecraftServerSettingsService;
        this.minecraftServerStateService = minecraftServerStateService;
        this.executorService = executorService;
    }
    
    public <V> CompletableFuture<V> submit(final Supplier<V> supplier) {
        return this.executorService.submit(supplier);
    }
    
    public CompletableFuture<Void> submit(final Runnable task) {
        return this.executorService.submit(task);
    }
    
    public MinecraftAllowListService allowListService() {
        return this.allowListService;
    }
    
    public MinecraftBanListService banListService() {
        return this.banListService;
    }
    
    public MinecraftPlayerListService playerListService() {
        return this.minecraftPlayerListService;
    }
    
    public MinecraftGameRuleService gameRuleService() {
        return this.gameRuleService;
    }
    
    public MinecraftOperatorListService operatorListService() {
        return this.minecraftOperatorListService;
    }
    
    public MinecraftServerSettingsService serverSettingsService() {
        return this.minecraftServerSettingsService;
    }
    
    public MinecraftServerStateService serverStateService() {
        return this.minecraftServerStateService;
    }
    
    public NotificationManager notificationManager() {
        return this.notificationManager;
    }
    
    public static MinecraftApi of(final DedicatedServer server) {
        final JsonRpcLogger jsonRpcLogger = new JsonRpcLogger();
        final MinecraftAllowListServiceImpl minecraftAllowListServiceImpl = new MinecraftAllowListServiceImpl(server, jsonRpcLogger);
        final MinecraftBanListServiceImpl minecraftBanListServiceImpl = new MinecraftBanListServiceImpl(server, jsonRpcLogger);
        final MinecraftPlayerListServiceImpl minecraftPlayerListServiceImpl = new MinecraftPlayerListServiceImpl(server, jsonRpcLogger);
        final MinecraftGameRuleServiceImpl minecraftGameRuleServiceImpl = new MinecraftGameRuleServiceImpl(server, jsonRpcLogger);
        final MinecraftOperatorListServiceImpl minecraftOperatorListServiceImpl = new MinecraftOperatorListServiceImpl(server, jsonRpcLogger);
        final MinecraftServerSettingsServiceImpl minecraftServerSettingsServiceImpl = new MinecraftServerSettingsServiceImpl(server, jsonRpcLogger);
        final MinecraftServerStateServiceImpl minecraftServerStateServiceImpl = new MinecraftServerStateServiceImpl(server, jsonRpcLogger);
        final MinecraftExecutorService minecraftExecutorService = new MinecraftExecutorServiceImpl(server);
        return new MinecraftApi(server.notificationManager(), minecraftAllowListServiceImpl, minecraftBanListServiceImpl, minecraftPlayerListServiceImpl, minecraftGameRuleServiceImpl, minecraftOperatorListServiceImpl, minecraftServerSettingsServiceImpl, minecraftServerStateServiceImpl, minecraftExecutorService);
    }
}
