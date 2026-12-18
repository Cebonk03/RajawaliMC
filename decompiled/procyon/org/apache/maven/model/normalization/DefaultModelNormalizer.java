// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.normalization;

import java.util.Collections;
import org.apache.maven.model.merge.MavenModelMerger;
import org.codehaus.plexus.util.StringUtils;
import java.util.Iterator;
import java.util.Map;
import org.apache.maven.model.Build;
import org.apache.maven.model.Dependency;
import java.util.List;
import java.util.Collection;
import java.util.ArrayList;
import org.apache.maven.model.Plugin;
import java.util.LinkedHashMap;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultModelNormalizer implements ModelNormalizer
{
    private DuplicateMerger merger;
    
    public DefaultModelNormalizer() {
        this.merger = new DuplicateMerger();
    }
    
    @Override
    public void mergeDuplicates(final Model model, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        final Build build = model.getBuild();
        if (build != null) {
            final List<Plugin> plugins = build.getPlugins();
            final Map<Object, Plugin> normalized = new LinkedHashMap<Object, Plugin>(plugins.size() * 2);
            for (final Plugin plugin : plugins) {
                final Object key = plugin.getKey();
                final Plugin first = normalized.get(key);
                if (first != null) {
                    this.merger.mergePlugin(plugin, first);
                }
                normalized.put(key, plugin);
            }
            if (plugins.size() != normalized.size()) {
                build.setPlugins(new ArrayList<Plugin>(normalized.values()));
            }
        }
        final List<Dependency> dependencies = model.getDependencies();
        final Map<String, Dependency> normalized2 = new LinkedHashMap<String, Dependency>(dependencies.size() * 2);
        for (final Dependency dependency : dependencies) {
            normalized2.put(dependency.getManagementKey(), dependency);
        }
        if (dependencies.size() != normalized2.size()) {
            model.setDependencies(new ArrayList<Dependency>(normalized2.values()));
        }
    }
    
    @Override
    public void injectDefaultValues(final Model model, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        this.injectDependencyDefaults(model.getDependencies());
        final Build build = model.getBuild();
        if (build != null) {
            for (final Plugin plugin : build.getPlugins()) {
                this.injectDependencyDefaults(plugin.getDependencies());
            }
        }
    }
    
    private void injectDependencyDefaults(final List<Dependency> dependencies) {
        for (final Dependency dependency : dependencies) {
            if (StringUtils.isEmpty(dependency.getScope())) {
                dependency.setScope("compile");
            }
        }
    }
    
    protected static class DuplicateMerger extends MavenModelMerger
    {
        public void mergePlugin(final Plugin target, final Plugin source) {
            super.mergePlugin(target, source, false, Collections.emptyMap());
        }
    }
}
