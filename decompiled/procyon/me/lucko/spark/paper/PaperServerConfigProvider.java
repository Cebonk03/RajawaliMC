// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper;

import java.util.Iterator;
import com.google.common.collect.ImmutableSet;
import me.lucko.spark.paper.common.platform.serverconfig.PropertiesConfigParser;
import com.google.common.collect.ImmutableMap;
import java.util.Collection;
import me.lucko.spark.paper.common.platform.serverconfig.ConfigParser;
import java.util.Map;
import me.lucko.spark.paper.common.platform.serverconfig.ServerConfigProvider;

public class PaperServerConfigProvider extends ServerConfigProvider
{
    private static final Map<String, ConfigParser> FILES;
    private static final Collection<String> HIDDEN_PATHS;
    
    public PaperServerConfigProvider() {
        super(PaperServerConfigProvider.FILES, PaperServerConfigProvider.HIDDEN_PATHS);
    }
    
    static {
        final ImmutableMap.Builder<String, ConfigParser> files = (ImmutableMap.Builder<String, ConfigParser>)ImmutableMap.builder().put("server.properties", PropertiesConfigParser.INSTANCE).put("bukkit.yml", (PropertiesConfigParser)PaperServerConfigProvider.YamlConfigParser.INSTANCE).put("spigot.yml", (PropertiesConfigParser)PaperServerConfigProvider.YamlConfigParser.INSTANCE).put("paper.yml", (PropertiesConfigParser)PaperServerConfigProvider.YamlConfigParser.INSTANCE).put("paper/", (PropertiesConfigParser)PaperServerConfigProvider.SplitYamlConfigParser.INSTANCE).put("purpur.yml", (PropertiesConfigParser)PaperServerConfigProvider.YamlConfigParser.INSTANCE).put("pufferfish.yml", (PropertiesConfigParser)PaperServerConfigProvider.YamlConfigParser.INSTANCE);
        for (final String config : ServerConfigProvider.getSystemPropertyList("spark.serverconfigs.extra")) {
            files.put(config, (ConfigParser)PaperServerConfigProvider.YamlConfigParser.INSTANCE);
        }
        final ImmutableSet.Builder<String> hiddenPaths = ImmutableSet.builder().addAll(PaperServerConfigProvider.BASE_HIDDEN_PATHS).add("database").add("settings.bungeecord-addresses").add("settings.velocity-support.secret").add("proxies.velocity.secret").add("world-settings.*.feature-seeds").add("world-settings.*.seed-*").add("feature-seeds").add("seed-*").addAll(ServerConfigProvider.getSystemPropertyList("spark.serverconfigs.hiddenpaths"));
        FILES = files.build();
        HIDDEN_PATHS = hiddenPaths.build();
    }
}
