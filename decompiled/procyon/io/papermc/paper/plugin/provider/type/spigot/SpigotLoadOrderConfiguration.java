// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.type.spigot;

import org.jetbrains.annotations.NotNull;
import java.util.Set;
import io.papermc.paper.plugin.configuration.PluginMeta;
import java.util.Iterator;
import java.util.HashSet;
import java.util.Collection;
import java.util.ArrayList;
import io.papermc.paper.plugin.provider.PluginProvider;
import java.util.Map;
import java.util.List;
import org.bukkit.plugin.PluginDescriptionFile;
import io.papermc.paper.plugin.provider.configuration.LoadOrderConfiguration;

public class SpigotLoadOrderConfiguration implements LoadOrderConfiguration
{
    private final PluginDescriptionFile meta;
    private final List<String> loadBefore;
    private final List<String> loadAfter;
    
    public SpigotLoadOrderConfiguration(final SpigotPluginProvider spigotPluginProvider, final Map<String, PluginProvider<?>> toLoad) {
        this.meta = spigotPluginProvider.getMeta();
        this.loadBefore = this.meta.getLoadBeforePlugins();
        (this.loadAfter = new ArrayList<String>()).addAll(this.meta.getDepend());
        this.loadAfter.addAll(this.meta.getSoftDepend());
        for (final String loadBefore : this.loadBefore) {
            this.loadAfter.remove(loadBefore);
        }
        final Iterator<String> iterators = this.loadAfter.iterator();
        while (iterators.hasNext()) {
            final String loadAfter = iterators.next();
            final PluginProvider<?> provider = toLoad.get(loadAfter);
            if (provider != null) {
                final PluginMeta configuration = provider.getMeta();
                final Set<String> dependencies = new HashSet<String>();
                dependencies.addAll(configuration.getPluginDependencies());
                dependencies.addAll(configuration.getPluginSoftDependencies());
                if (!configuration.getName().equals(this.meta.getName()) && !dependencies.contains(this.meta.getName())) {
                    continue;
                }
                iterators.remove();
            }
        }
    }
    
    @NotNull
    @Override
    public List<String> getLoadBefore() {
        return this.loadBefore;
    }
    
    @NotNull
    @Override
    public List<String> getLoadAfter() {
        return this.loadAfter;
    }
    
    @NotNull
    @Override
    public PluginMeta getMeta() {
        return this.meta;
    }
}
