// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.adventure;

import org.bukkit.entity.Player;
import org.bukkit.Bukkit;
import java.util.Collection;
import java.util.HashSet;
import org.bukkit.craftbukkit.util.LazyPlayerSet;
import java.util.Set;
import net.minecraft.server.MinecraftServer;
import net.kyori.adventure.audience.Audience;
import org.bukkit.craftbukkit.util.LazyHashSet;

final class LazyChatAudienceSet extends LazyHashSet<Audience>
{
    private final MinecraftServer server;
    
    public LazyChatAudienceSet(final MinecraftServer server) {
        this.server = server;
    }
    
    @Override
    protected Set<Audience> makeReference() {
        final Set<Player> playerSet = LazyPlayerSet.makePlayerSet(this.server);
        final HashSet<Audience> audiences = new HashSet<Audience>(playerSet);
        audiences.add(Bukkit.getConsoleSender());
        return audiences;
    }
}
