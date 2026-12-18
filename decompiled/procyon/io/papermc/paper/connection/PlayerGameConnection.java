// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.connection;

import org.bukkit.entity.Player;

public interface PlayerGameConnection extends PlayerCommonConnection
{
    void reenterConfiguration();
    
    Player getPlayer();
}
