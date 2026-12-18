// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.management;

import java.util.Collection;
import java.util.ArrayList;
import org.apache.maven.model.PluginExecution;
import java.util.Iterator;
import java.util.Map;
import java.util.List;
import java.util.Collections;
import org.apache.maven.model.Plugin;
import java.util.LinkedHashMap;
import org.apache.maven.model.PluginManagement;
import org.apache.maven.model.Build;
import org.apache.maven.model.PluginContainer;
import org.apache.maven.model.merge.MavenModelMerger;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultPluginManagementInjector implements PluginManagementInjector
{
    private ManagementModelMerger merger;
    
    public DefaultPluginManagementInjector() {
        this.merger = new ManagementModelMerger();
    }
    
    @Override
    public void injectManagement(final Model model, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        this.merger.mergeManagedBuildPlugins(model);
    }
    
    protected static class ManagementModelMerger extends MavenModelMerger
    {
        public void mergeManagedBuildPlugins(final Model model) {
            final Build build = model.getBuild();
            if (build != null) {
                final PluginManagement pluginManagement = build.getPluginManagement();
                if (pluginManagement != null) {
                    this.mergePluginContainerPlugins(build, pluginManagement);
                }
            }
        }
        
        private void mergePluginContainerPlugins(final PluginContainer target, final PluginContainer source) {
            final List<Plugin> src = source.getPlugins();
            if (!src.isEmpty()) {
                final List<Plugin> tgt = target.getPlugins();
                final Map<Object, Plugin> managedPlugins = new LinkedHashMap<Object, Plugin>(src.size() * 2);
                final Map<Object, Object> context = Collections.emptyMap();
                for (final Plugin element : src) {
                    final Object key = this.getPluginKey(element);
                    managedPlugins.put(key, element);
                }
                for (final Plugin element : tgt) {
                    final Object key = this.getPluginKey(element);
                    final Plugin managedPlugin = managedPlugins.get(key);
                    if (managedPlugin != null) {
                        this.mergePlugin(element, managedPlugin, false, context);
                    }
                }
            }
        }
        
        @Override
        protected void mergePlugin_Executions(final Plugin target, final Plugin source, final boolean sourceDominant, final Map<Object, Object> context) {
            final List<PluginExecution> src = source.getExecutions();
            if (!src.isEmpty()) {
                final List<PluginExecution> tgt = target.getExecutions();
                final Map<Object, PluginExecution> merged = new LinkedHashMap<Object, PluginExecution>((src.size() + tgt.size()) * 2);
                for (final PluginExecution element : src) {
                    final Object key = this.getPluginExecutionKey(element);
                    merged.put(key, element.clone());
                }
                for (final PluginExecution element : tgt) {
                    final Object key = this.getPluginExecutionKey(element);
                    final PluginExecution existing = merged.get(key);
                    if (existing != null) {
                        this.mergePluginExecution(element, existing, sourceDominant, context);
                    }
                    merged.put(key, element);
                }
                target.setExecutions(new ArrayList<PluginExecution>(merged.values()));
            }
        }
    }
}
