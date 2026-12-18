// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.jsonrpc.internalapi;

import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.level.GameType;
import net.minecraft.world.Difficulty;
import net.minecraft.server.jsonrpc.methods.ClientInfo;

public interface MinecraftServerSettingsService
{
    boolean isAutoSave();
    
    boolean setAutoSave(final boolean p0, final ClientInfo p1);
    
    Difficulty getDifficulty();
    
    Difficulty setDifficulty(final Difficulty p0, final ClientInfo p1);
    
    boolean isEnforceWhitelist();
    
    boolean setEnforceWhitelist(final boolean p0, final ClientInfo p1);
    
    boolean isUsingWhitelist();
    
    boolean setUsingWhitelist(final boolean p0, final ClientInfo p1);
    
    int getMaxPlayers();
    
    int setMaxPlayers(final int p0, final ClientInfo p1);
    
    int getPauseWhenEmptySeconds();
    
    int setPauseWhenEmptySeconds(final int p0, final ClientInfo p1);
    
    int getPlayerIdleTimeout();
    
    int setPlayerIdleTimeout(final int p0, final ClientInfo p1);
    
    boolean allowFlight();
    
    boolean setAllowFlight(final boolean p0, final ClientInfo p1);
    
    int getSpawnProtectionRadius();
    
    int setSpawnProtectionRadius(final int p0, final ClientInfo p1);
    
    String getMotd();
    
    String setMotd(final String p0, final ClientInfo p1);
    
    boolean forceGameMode();
    
    boolean setForceGameMode(final boolean p0, final ClientInfo p1);
    
    GameType getGameMode();
    
    GameType setGameMode(final GameType p0, final ClientInfo p1);
    
    int getViewDistance();
    
    int setViewDistance(final int p0, final ClientInfo p1);
    
    int getSimulationDistance();
    
    int setSimulationDistance(final int p0, final ClientInfo p1);
    
    boolean acceptsTransfers();
    
    boolean setAcceptsTransfers(final boolean p0, final ClientInfo p1);
    
    int getStatusHeartbeatInterval();
    
    int setStatusHeartbeatInterval(final int p0, final ClientInfo p1);
    
    LevelBasedPermissionSet getOperatorUserPermissions();
    
    LevelBasedPermissionSet setOperatorUserPermissions(final LevelBasedPermissionSet p0, final ClientInfo p1);
    
    boolean hidesOnlinePlayers();
    
    boolean setHidesOnlinePlayers(final boolean p0, final ClientInfo p1);
    
    boolean repliesToStatus();
    
    boolean setRepliesToStatus(final boolean p0, final ClientInfo p1);
    
    int getEntityBroadcastRangePercentage();
    
    int setEntityBroadcastRangePercentage(final int p0, final ClientInfo p1);
}
