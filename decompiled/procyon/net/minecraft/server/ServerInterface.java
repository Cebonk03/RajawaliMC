// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server;

import net.minecraft.server.dedicated.DedicatedServerProperties;

public interface ServerInterface extends ServerInfo
{
    DedicatedServerProperties getProperties();
    
    String getServerIp();
    
    int getServerPort();
    
    String getServerName();
    
    String[] getPlayerNames();
    
    String getLevelIdName();
    
    String getPluginNames();
    
    String runCommand(final String p0);
}
