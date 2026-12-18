// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.craftbukkit.util;

import java.util.Iterator;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import java.util.HashSet;
import com.google.common.base.Preconditions;
import java.util.Set;
import net.minecraft.server.MinecraftServer;
import org.bukkit.entity.Player;

public class LazyPlayerSet extends LazyHashSet<Player>
{
    private final MinecraftServer server;
    
    public LazyPlayerSet(final MinecraftServer server) {
        this.server = server;
    }
    
    @Override
    protected Set<Player> makeReference() {
        Preconditions.checkState(super.reference == null, (Object)"Reference already created!");
        return makePlayerSet(this.server);
    }
    
    public static Set<Player> makePlayerSet(final MinecraftServer server) {
        final List<ServerPlayer> players = server.getPlayerList().players;
        final Set<Player> reference = new HashSet<Player>(players.size());
        for (final ServerPlayer player : players) {
            reference.add(player.getBukkitEntity());
        }
        return reference;
    }
}
