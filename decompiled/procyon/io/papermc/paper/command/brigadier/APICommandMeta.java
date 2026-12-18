// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.command.brigadier;

import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import io.papermc.paper.plugin.configuration.PluginMeta;
import org.jspecify.annotations.NullMarked;

@NullMarked
record APICommandMeta(PluginMeta pluginMeta, String description, List<String> aliases, String helpCommandNamespace) {
    public APICommandMeta(final PluginMeta pluginMeta, final String description) {
        this(pluginMeta, description, Collections.emptyList(), null);
    }
    
    public APICommandMeta {
        aliases = List.copyOf((Collection<? extends String>)aliases);
    }
    
    public Plugin plugin() {
        return (this.pluginMeta == null) ? null : Objects.requireNonNull(Bukkit.getPluginManager().getPlugin(this.pluginMeta.getName()));
    }
    
    public APICommandMeta withAliases(final List<String> registeredAliases) {
        return new APICommandMeta(this.pluginMeta, this.description, List.copyOf((Collection<? extends String>)registeredAliases), this.helpCommandNamespace);
    }
}
