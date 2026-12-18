// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.logging.log4j.core.config;

import org.apache.logging.log4j.core.config.plugins.PluginFactory;
import java.util.stream.Collector;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.Arrays;
import java.util.LinkedHashSet;
import org.apache.logging.log4j.core.config.plugins.PluginElement;
import java.util.Objects;
import java.util.Set;
import org.apache.logging.log4j.core.config.plugins.Plugin;

@Plugin(name = "MonitorResources", category = "Core", printObject = true)
public final class MonitorResources
{
    private final Set<MonitorResource> resources;
    
    private MonitorResources(final Set<MonitorResource> resources) {
        this.resources = Objects.requireNonNull(resources, "resources");
    }
    
    @PluginFactory
    public static MonitorResources createMonitorResources(@PluginElement("monitorResource") final MonitorResource[] resources) {
        Objects.requireNonNull(resources, "resources");
        final LinkedHashSet<MonitorResource> distinctResources = Arrays.stream(resources).collect((Collector<? super MonitorResource, ?, LinkedHashSet<MonitorResource>>)Collectors.toCollection((Supplier<R>)LinkedHashSet::new));
        return new MonitorResources(distinctResources);
    }
    
    public Set<MonitorResource> getResources() {
        return this.resources;
    }
}
