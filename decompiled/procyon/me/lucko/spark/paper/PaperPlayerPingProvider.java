// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper;

import java.util.Iterator;
import org.bukkit.entity.Player;
import com.google.common.collect.ImmutableMap;
import java.util.Map;
import org.bukkit.Server;
import me.lucko.spark.paper.common.monitor.ping.PlayerPingProvider;

public class PaperPlayerPingProvider implements PlayerPingProvider
{
    private final Server server;
    
    public PaperPlayerPingProvider(final Server server) {
        this.server = server;
    }
    
    @Override
    public Map<String, Integer> poll() {
        final ImmutableMap.Builder<String, Integer> builder = ImmutableMap.builder();
        for (final Player player : this.server.getOnlinePlayers()) {
            builder.put(player.getName(), player.getPing());
        }
        return builder.build();
    }
}
