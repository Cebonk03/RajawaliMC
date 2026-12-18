// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.plugin;

import java.util.Iterator;
import org.apache.maven.model.PluginExecution;
import org.codehaus.plexus.util.xml.Xpp3Dom;
import org.apache.maven.model.Plugin;
import java.util.List;
import org.apache.maven.model.PluginManagement;
import org.apache.maven.model.Build;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultPluginConfigurationExpander implements PluginConfigurationExpander
{
    @Override
    public void expandPluginConfiguration(final Model model, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        final Build build = model.getBuild();
        if (build != null) {
            this.expand(build.getPlugins());
            final PluginManagement pluginManagement = build.getPluginManagement();
            if (pluginManagement != null) {
                this.expand(pluginManagement.getPlugins());
            }
        }
    }
    
    private void expand(final List<Plugin> plugins) {
        for (final Plugin plugin : plugins) {
            final Xpp3Dom pluginConfiguration = (Xpp3Dom)plugin.getConfiguration();
            if (pluginConfiguration != null) {
                for (final PluginExecution execution : plugin.getExecutions()) {
                    Xpp3Dom executionConfiguration = (Xpp3Dom)execution.getConfiguration();
                    executionConfiguration = Xpp3Dom.mergeXpp3Dom(executionConfiguration, new Xpp3Dom(pluginConfiguration));
                    execution.setConfiguration(executionConfiguration);
                }
            }
        }
    }
}
