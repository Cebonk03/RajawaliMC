// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.configuration.legacy;

import org.spongepowered.configurate.util.NamingSchemes;
import org.spongepowered.configurate.ConfigurationNode;
import org.spigotmc.SpigotWorldConfig;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;

public class MaxEntityCollisionsInitializer implements NodeResolver
{
    private final String name;
    private final SpigotWorldConfig spigotConfig;
    
    public MaxEntityCollisionsInitializer(final String name, final SpigotWorldConfig spigotConfig) {
        this.name = name;
        this.spigotConfig = spigotConfig;
    }
    
    public ConfigurationNode resolve(final ConfigurationNode parent) {
        final String key = NamingSchemes.LOWER_CASE_DASHED.coerce(this.name);
        final ConfigurationNode node = parent.node(new Object[] { key });
        final int old = this.spigotConfig.getInt("max-entity-collisions", -1, false);
        if (node.virtual() && old > -1) {
            node.raw((Object)old);
        }
        return node;
    }
}
