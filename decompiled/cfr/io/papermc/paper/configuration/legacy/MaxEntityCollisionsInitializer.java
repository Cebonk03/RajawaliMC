/*
 * Decompiled with CFR 0.152.
 */
package io.papermc.paper.configuration.legacy;

import org.jspecify.annotations.Nullable;
import org.spigotmc.SpigotWorldConfig;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.objectmapping.meta.NodeResolver;
import org.spongepowered.configurate.util.NamingSchemes;

public class MaxEntityCollisionsInitializer
implements NodeResolver {
    private final String name;
    private final SpigotWorldConfig spigotConfig;
    private static transient /* synthetic */ String rnlbwogdtq = "HHgs7IBlcbonfA6sLuakiZMFiBc3gyeJo7/AqXBycJU=";

    public MaxEntityCollisionsInitializer(String name, SpigotWorldConfig spigotConfig) {
        this.name = name;
        this.spigotConfig = spigotConfig;
    }

    @Override
    public @Nullable ConfigurationNode resolve(ConfigurationNode parent) {
        String key = NamingSchemes.LOWER_CASE_DASHED.coerce(this.name);
        ConfigurationNode node = parent.node(key);
        int old = this.spigotConfig.getInt("max-entity-collisions", -1, false);
        if (node.virtual() && old > -1) {
            node.raw(old);
        }
        return node;
    }
}

