// 
// Decompiled by Procyon v0.6.0
// 

package org.bukkit.plugin;

import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.resolver.Resolver;

final class PluginDescriptionResolver extends Resolver
{
    protected void addImplicitResolvers() {
        this.addImplicitResolver(Tag.BOOL, PluginDescriptionResolver.BOOL, "yYnNtTfFoO");
        this.addImplicitResolver(Tag.INT, PluginDescriptionResolver.INT, "-+0123456789");
        this.addImplicitResolver(Tag.MERGE, PluginDescriptionResolver.MERGE, "<");
        this.addImplicitResolver(Tag.NULL, PluginDescriptionResolver.NULL, "~nN\u0000");
        this.addImplicitResolver(Tag.NULL, PluginDescriptionResolver.EMPTY, (String)null);
        this.addImplicitResolver(Tag.TIMESTAMP, PluginDescriptionResolver.TIMESTAMP, "0123456789");
    }
}
