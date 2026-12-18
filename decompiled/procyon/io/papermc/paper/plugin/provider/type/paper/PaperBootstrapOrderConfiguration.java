// 
// Decompiled by Procyon v0.6.0
// 

package io.papermc.paper.plugin.provider.type.paper;

import io.papermc.paper.plugin.configuration.PluginMeta;
import org.jetbrains.annotations.NotNull;
import java.util.Iterator;
import io.papermc.paper.plugin.provider.configuration.type.DependencyConfiguration;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import io.papermc.paper.plugin.provider.configuration.PaperPluginMeta;
import io.papermc.paper.plugin.provider.configuration.LoadOrderConfiguration;

public class PaperBootstrapOrderConfiguration implements LoadOrderConfiguration
{
    private final PaperPluginMeta paperPluginMeta;
    private final List<String> loadBefore;
    private final List<String> loadAfter;
    
    public PaperBootstrapOrderConfiguration(final PaperPluginMeta paperPluginMeta) {
        this.loadBefore = new ArrayList<String>();
        this.loadAfter = new ArrayList<String>();
        this.paperPluginMeta = paperPluginMeta;
        for (final Map.Entry<String, DependencyConfiguration> configuration : paperPluginMeta.getBootstrapDependencies().entrySet()) {
            final String name = configuration.getKey();
            final DependencyConfiguration dependencyConfiguration = configuration.getValue();
            if (dependencyConfiguration.load() == DependencyConfiguration.LoadOrder.AFTER) {
                this.loadBefore.add(name);
            }
            else {
                if (dependencyConfiguration.load() != DependencyConfiguration.LoadOrder.BEFORE) {
                    continue;
                }
                this.loadAfter.add(name);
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
        return this.paperPluginMeta;
    }
}
