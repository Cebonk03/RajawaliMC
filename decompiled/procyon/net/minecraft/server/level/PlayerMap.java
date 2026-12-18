// 
// Decompiled by Procyon v0.6.0
// 

package net.minecraft.server.level;

import java.util.Set;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;

public final class PlayerMap
{
    private final Object2BooleanMap<ServerPlayer> players;
    
    public PlayerMap() {
        this.players = new Object2BooleanOpenHashMap<ServerPlayer>();
    }
    
    public Set<ServerPlayer> getAllPlayers() {
        return this.players.keySet();
    }
    
    public void addPlayer(final ServerPlayer player, final boolean skipPlayer) {
        this.players.put(player, skipPlayer);
    }
    
    public void removePlayer(final ServerPlayer player) {
        this.players.removeBoolean(player);
    }
    
    public void ignorePlayer(final ServerPlayer player) {
        this.players.replace(player, true);
    }
    
    public void unIgnorePlayer(final ServerPlayer player) {
        this.players.replace(player, false);
    }
    
    public boolean ignoredOrUnknown(final ServerPlayer player) {
        return this.players.getOrDefault(player, true);
    }
    
    public boolean ignored(final ServerPlayer player) {
        return this.players.getBoolean(player);
    }
}
