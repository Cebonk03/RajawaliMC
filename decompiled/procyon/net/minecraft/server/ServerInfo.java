// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

public interface ServerInfo
{
    String getMotd();
    
    String getServerVersion();
    
    int getPlayerCount();
    
    int getMaxPlayers();
}
