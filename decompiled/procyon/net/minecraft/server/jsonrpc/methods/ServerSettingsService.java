// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.methods;

import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.world.level.GameType;
import net.minecraft.world.Difficulty;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;

public class ServerSettingsService
{
    public static boolean autosave(final MinecraftApi api) {
        return api.serverSettingsService().isAutoSave();
    }
    
    public static boolean setAutosave(final MinecraftApi api, final boolean autoSave, final ClientInfo client) {
        return api.serverSettingsService().setAutoSave(autoSave, client);
    }
    
    public static Difficulty difficulty(final MinecraftApi api) {
        return api.serverSettingsService().getDifficulty();
    }
    
    public static Difficulty setDifficulty(final MinecraftApi api, final Difficulty difficulty, final ClientInfo client) {
        return api.serverSettingsService().setDifficulty(difficulty, client);
    }
    
    public static boolean enforceAllowlist(final MinecraftApi api) {
        return api.serverSettingsService().isEnforceWhitelist();
    }
    
    public static boolean setEnforceAllowlist(final MinecraftApi api, final boolean enforceAllowlist, final ClientInfo client) {
        return api.serverSettingsService().setEnforceWhitelist(enforceAllowlist, client);
    }
    
    public static boolean usingAllowlist(final MinecraftApi api) {
        return api.serverSettingsService().isUsingWhitelist();
    }
    
    public static boolean setUsingAllowlist(final MinecraftApi api, final boolean usingAllowlist, final ClientInfo client) {
        return api.serverSettingsService().setUsingWhitelist(usingAllowlist, client);
    }
    
    public static int maxPlayers(final MinecraftApi api) {
        return api.serverSettingsService().getMaxPlayers();
    }
    
    public static int setMaxPlayers(final MinecraftApi api, final int maxPlayers, final ClientInfo client) {
        return api.serverSettingsService().setMaxPlayers(maxPlayers, client);
    }
    
    public static int pauseWhenEmpty(final MinecraftApi api) {
        return api.serverSettingsService().getPauseWhenEmptySeconds();
    }
    
    public static int setPauseWhenEmpty(final MinecraftApi api, final int pauseWhenEmptySeconds, final ClientInfo client) {
        return api.serverSettingsService().setPauseWhenEmptySeconds(pauseWhenEmptySeconds, client);
    }
    
    public static int playerIdleTimeout(final MinecraftApi api) {
        return api.serverSettingsService().getPlayerIdleTimeout();
    }
    
    public static int setPlayerIdleTimeout(final MinecraftApi api, final int idleTimeout, final ClientInfo client) {
        return api.serverSettingsService().setPlayerIdleTimeout(idleTimeout, client);
    }
    
    public static boolean allowFlight(final MinecraftApi api) {
        return api.serverSettingsService().allowFlight();
    }
    
    public static boolean setAllowFlight(final MinecraftApi api, final boolean allowFlight, final ClientInfo client) {
        return api.serverSettingsService().setAllowFlight(allowFlight, client);
    }
    
    public static int spawnProtection(final MinecraftApi api) {
        return api.serverSettingsService().getSpawnProtectionRadius();
    }
    
    public static int setSpawnProtection(final MinecraftApi api, final int radius, final ClientInfo client) {
        return api.serverSettingsService().setSpawnProtectionRadius(radius, client);
    }
    
    public static String motd(final MinecraftApi api) {
        return api.serverSettingsService().getMotd();
    }
    
    public static String setMotd(final MinecraftApi api, final String motd, final ClientInfo client) {
        return api.serverSettingsService().setMotd(motd, client);
    }
    
    public static boolean forceGameMode(final MinecraftApi api) {
        return api.serverSettingsService().forceGameMode();
    }
    
    public static boolean setForceGameMode(final MinecraftApi api, final boolean forceGameMode, final ClientInfo client) {
        return api.serverSettingsService().setForceGameMode(forceGameMode, client);
    }
    
    public static GameType gameMode(final MinecraftApi api) {
        return api.serverSettingsService().getGameMode();
    }
    
    public static GameType setGameMode(final MinecraftApi api, final GameType gameMode, final ClientInfo client) {
        return api.serverSettingsService().setGameMode(gameMode, client);
    }
    
    public static int viewDistance(final MinecraftApi api) {
        return api.serverSettingsService().getViewDistance();
    }
    
    public static int setViewDistance(final MinecraftApi api, final int viewDistance, final ClientInfo client) {
        return api.serverSettingsService().setViewDistance(viewDistance, client);
    }
    
    public static int simulationDistance(final MinecraftApi api) {
        return api.serverSettingsService().getSimulationDistance();
    }
    
    public static int setSimulationDistance(final MinecraftApi api, final int simulationDistance, final ClientInfo client) {
        return api.serverSettingsService().setSimulationDistance(simulationDistance, client);
    }
    
    public static boolean acceptTransfers(final MinecraftApi api) {
        return api.serverSettingsService().acceptsTransfers();
    }
    
    public static boolean setAcceptTransfers(final MinecraftApi api, final boolean acceptsTransfers, final ClientInfo client) {
        return api.serverSettingsService().setAcceptsTransfers(acceptsTransfers, client);
    }
    
    public static int statusHeartbeatInterval(final MinecraftApi api) {
        return api.serverSettingsService().getStatusHeartbeatInterval();
    }
    
    public static int setStatusHeartbeatInterval(final MinecraftApi api, final int heartbeatInterval, final ClientInfo client) {
        return api.serverSettingsService().setStatusHeartbeatInterval(heartbeatInterval, client);
    }
    
    public static PermissionLevel operatorUserPermissionLevel(final MinecraftApi api) {
        return api.serverSettingsService().getOperatorUserPermissions().level();
    }
    
    public static PermissionLevel setOperatorUserPermissionLevel(final MinecraftApi api, final PermissionLevel permissionLevel, final ClientInfo client) {
        return api.serverSettingsService().setOperatorUserPermissions(LevelBasedPermissionSet.forLevel(permissionLevel), client).level();
    }
    
    public static boolean hidesOnlinePlayers(final MinecraftApi api) {
        return api.serverSettingsService().hidesOnlinePlayers();
    }
    
    public static boolean setHidesOnlinePlayers(final MinecraftApi api, final boolean hidesOnlinePlayers, final ClientInfo client) {
        return api.serverSettingsService().setHidesOnlinePlayers(hidesOnlinePlayers, client);
    }
    
    public static boolean repliesToStatus(final MinecraftApi api) {
        return api.serverSettingsService().repliesToStatus();
    }
    
    public static boolean setRepliesToStatus(final MinecraftApi api, final boolean repliesToStatus, final ClientInfo client) {
        return api.serverSettingsService().setRepliesToStatus(repliesToStatus, client);
    }
    
    public static int entityBroadcastRangePercentage(final MinecraftApi api) {
        return api.serverSettingsService().getEntityBroadcastRangePercentage();
    }
    
    public static int setEntityBroadcastRangePercentage(final MinecraftApi api, final int entityBroadcastRangePercentage, final ClientInfo client) {
        return api.serverSettingsService().setEntityBroadcastRangePercentage(entityBroadcastRangePercentage, client);
    }
}
