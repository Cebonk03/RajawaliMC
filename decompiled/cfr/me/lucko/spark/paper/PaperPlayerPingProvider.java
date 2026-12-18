/*
 * Decompiled with CFR 0.152.
 */
package me.lucko.spark.paper;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import me.lucko.spark.paper.common.monitor.ping.PlayerPingProvider;
import org.bukkit.Server;
import org.bukkit.entity.Player;

public class PaperPlayerPingProvider
implements PlayerPingProvider {
    private final Server server;
    private static transient /* synthetic */ String idCpVtUcpq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public PaperPlayerPingProvider(Server server) {
        this.server = server;
    }

    @Override
    public Map<String, Integer> poll() {
        ImmutableMap.Builder<String, Integer> builder = ImmutableMap.builder();
        for (Player player : this.server.getOnlinePlayers()) {
            builder.put(player.getName(), player.getPing());
        }
        return builder.build();
    }
}

