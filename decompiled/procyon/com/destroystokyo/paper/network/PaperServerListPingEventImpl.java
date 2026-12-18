// 
// Decompiled by Procyon v0.6.0
// 

package com.destroystokyo.paper.network;

import net.minecraft.server.level.ServerPlayer;
import org.bukkit.entity.Player;
import javax.annotation.Nullable;
import org.bukkit.util.CachedServerIcon;
import net.minecraft.server.MinecraftServer;
import com.destroystokyo.paper.event.server.PaperServerListPingEvent;

class PaperServerListPingEventImpl extends PaperServerListPingEvent
{
    private final MinecraftServer server;
    
    PaperServerListPingEventImpl(final MinecraftServer server, final StatusClient client, final int protocolVersion, @Nullable final CachedServerIcon icon) {
        super(client, server.motd(), server.getPlayerCount(), server.getMaxPlayers(), server.getServerModName() + " " + server.getServerVersion(), protocolVersion, icon);
        this.server = server;
    }
    
    @Override
    protected final Object[] getOnlinePlayers() {
        return this.server.getPlayerList().players.toArray();
    }
    
    @Override
    protected final Player getBukkitPlayer(final Object player) {
        return ((ServerPlayer)player).getBukkitEntity();
    }
}
