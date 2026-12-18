// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.legacy;

import org.spongepowered.configurate.util.NamingSchemes;
import org.spongepowered.configurate.ConfigurationNode;
import org.spigotmc.SpigotWorldConfig;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;

public final class SpawnLoadedRangeInitializer implements NodeResolver
{
    private final String name;
    private final SpigotWorldConfig spigotConfig;
    
    public SpawnLoadedRangeInitializer(final String name, final SpigotWorldConfig spigotConfig) {
        this.name = name;
        this.spigotConfig = spigotConfig;
    }
    
    public ConfigurationNode resolve(final ConfigurationNode parent) {
        final String key = NamingSchemes.LOWER_CASE_DASHED.coerce(this.name);
        final ConfigurationNode node = parent.node(new Object[] { key });
        if (node.virtual()) {
            node.raw((Object)Math.min(this.spigotConfig.viewDistance, 10));
        }
        return node;
    }
}
