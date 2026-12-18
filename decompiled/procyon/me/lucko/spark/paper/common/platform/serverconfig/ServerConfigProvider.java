// 
// Decompiled by Procyon v0.6.0
// 

package me.lucko.spark.paper.common.platform.serverconfig;

import com.google.common.collect.ImmutableSet;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import me.lucko.spark.paper.common.platform.MetadataProvider;

public abstract class ServerConfigProvider implements MetadataProvider
{
    protected static final Set<String> BASE_HIDDEN_PATHS;
    private final Map<String, ConfigParser> files;
    private final ExcludedConfigFilter hiddenPathFilters;
    
    protected ServerConfigProvider(final Map<String, ConfigParser> files, final Collection<String> hiddenPaths) {
        this.files = files;
        this.hiddenPathFilters = new ExcludedConfigFilter((Collection)hiddenPaths);
    }
    
    @Override
    public final Map<String, JsonElement> get() {
        final ImmutableMap.Builder<String, JsonElement> builder = ImmutableMap.builder();
        this.files.forEach((path, parser) -> {
            try {
                final JsonElement json = parser.load(path, this.hiddenPathFilters);
                if (json != null) {
                    builder.put(path, json);
                }
            }
            catch (final Exception e) {
                e.printStackTrace();
            }
            return;
        });
        return builder.build();
    }
    
    protected static List<String> getSystemPropertyList(final String property) {
        final String value = System.getProperty(property);
        return (value == null) ? Collections.emptyList() : Arrays.asList(value.split(","));
    }
    
    static {
        BASE_HIDDEN_PATHS = ImmutableSet.of("server-ip", "motd", "resource-pack", "rcon<dot>password", "rcon<dot>ip", "level-seed", new String[] { "management-server-secret", "management-server-tls-keystore-password" });
    }
}
