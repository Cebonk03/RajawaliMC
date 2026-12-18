// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.inheritance;

import org.apache.maven.model.ReportPlugin;
import org.apache.maven.model.Reporting;
import org.apache.maven.model.ConfigurationContainer;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import org.apache.maven.model.Plugin;
import java.util.LinkedHashMap;
import org.apache.maven.model.PluginContainer;
import org.apache.maven.model.InputLocation;
import java.util.Properties;
import org.apache.maven.model.ModelBase;
import org.codehaus.plexus.util.StringUtils;
import org.apache.maven.model.merge.MavenModelMerger;
import java.util.Iterator;
import java.util.Map;
import java.util.HashMap;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultInheritanceAssembler implements InheritanceAssembler
{
    private InheritanceModelMerger merger;
    private static final String CHILD_DIRECTORY = "child-directory";
    private static final String CHILD_DIRECTORY_PROPERTY = "project.directory";
    
    public DefaultInheritanceAssembler() {
        this.merger = new InheritanceModelMerger();
    }
    
    @Override
    public void assembleModelInheritance(final Model child, final Model parent, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        final Map<Object, Object> hints = new HashMap<Object, Object>();
        final String childPath = child.getProperties().getProperty("project.directory", child.getArtifactId());
        hints.put("child-directory", childPath);
        hints.put("child-path-adjustment", this.getChildPathAdjustment(child, parent, childPath));
        this.merger.merge(child, parent, false, hints);
    }
    
    private String getChildPathAdjustment(final Model child, final Model parent, final String childDirectory) {
        String adjustment = "";
        if (parent != null) {
            String childName = child.getArtifactId();
            if (child.getProjectDirectory() != null) {
                childName = child.getProjectDirectory().getName();
            }
            for (String module : parent.getModules()) {
                module = module.replace('\\', '/');
                if (module.regionMatches(true, module.length() - 4, ".xml", 0, 4)) {
                    module = module.substring(0, module.lastIndexOf(47) + 1);
                }
                String moduleName = module;
                if (moduleName.endsWith("/")) {
                    moduleName = moduleName.substring(0, moduleName.length() - 1);
                }
                final int lastSlash = moduleName.lastIndexOf(47);
                moduleName = moduleName.substring(lastSlash + 1);
                if ((moduleName.equals(childName) || moduleName.equals(childDirectory)) && lastSlash >= 0) {
                    adjustment = module.substring(0, lastSlash);
                    break;
                }
            }
        }
        return adjustment;
    }
    
    protected static class InheritanceModelMerger extends MavenModelMerger
    {
        @Override
        protected String extrapolateChildUrl(final String parentUrl, final boolean appendPath, final Map<Object, Object> context) {
            final Object childDirectory = context.get("child-directory");
            final Object childPathAdjustment = context.get("child-path-adjustment");
            if (StringUtils.isBlank(parentUrl) || childDirectory == null || childPathAdjustment == null || !appendPath) {
                return parentUrl;
            }
            return this.appendPath(parentUrl, childDirectory.toString(), childPathAdjustment.toString());
        }
        
        private String appendPath(final String parentUrl, final String childPath, final String pathAdjustment) {
            final StringBuilder url = new StringBuilder(parentUrl.length() + pathAdjustment.length() + childPath.length() + ((pathAdjustment.length() == 0) ? 1 : 2));
            url.append(parentUrl);
            this.concatPath(url, pathAdjustment);
            this.concatPath(url, childPath);
            return url.toString();
        }
        
        private void concatPath(final StringBuilder url, final String path) {
            if (path.length() > 0) {
                final boolean initialUrlEndsWithSlash = url.charAt() == '/';
                final boolean pathStartsWithSlash = path.charAt(0) == '/';
                if (pathStartsWithSlash) {
                    if (initialUrlEndsWithSlash) {
                        url.setLength();
                    }
                }
                else if (!initialUrlEndsWithSlash) {
                    url.append('/');
                }
                url.append(path);
                if (initialUrlEndsWithSlash && !path.endsWith("/")) {
                    url.append('/');
                }
            }
        }
        
        @Override
        protected void mergeModelBase_Properties(final ModelBase target, final ModelBase source, final boolean sourceDominant, final Map<Object, Object> context) {
            final Properties merged = new Properties();
            if (sourceDominant) {
                merged.putAll(target.getProperties());
                this.putAll(merged, source.getProperties(), "project.directory");
            }
            else {
                this.putAll(merged, source.getProperties(), "project.directory");
                merged.putAll(target.getProperties());
            }
            target.setProperties(merged);
            target.setLocation("properties", InputLocation.merge(target.getLocation("properties"), source.getLocation("properties"), sourceDominant));
        }
        
        private void putAll(final Map<Object, Object> s, final Map<Object, Object> t, final Object excludeKey) {
            for (final Map.Entry<Object, Object> e : t.entrySet()) {
                if (!e.getKey().equals(excludeKey)) {
                    s.put(e.getKey(), e.getValue());
                }
            }
        }
        
        @Override
        protected void mergePluginContainer_Plugins(final PluginContainer target, final PluginContainer source, final boolean sourceDominant, final Map<Object, Object> context) {
            final List<Plugin> src = source.getPlugins();
            if (!src.isEmpty()) {
                final List<Plugin> tgt = target.getPlugins();
                final Map<Object, Plugin> master = new LinkedHashMap<Object, Plugin>(src.size() * 2);
                for (final Plugin element : src) {
                    if (element.isInherited() || !element.getExecutions().isEmpty()) {
                        final Plugin plugin = new Plugin();
                        plugin.setLocation("", element.getLocation(""));
                        plugin.setGroupId(null);
                        this.mergePlugin(plugin, element, sourceDominant, context);
                        final Object key = this.getPluginKey(element);
                        master.put(key, plugin);
                    }
                }
                final Map<Object, List<Plugin>> predecessors = new LinkedHashMap<Object, List<Plugin>>();
                List<Plugin> pending = new ArrayList<Plugin>();
                for (final Plugin element2 : tgt) {
                    final Object key2 = this.getPluginKey(element2);
                    final Plugin existing = master.get(key2);
                    if (existing != null) {
                        this.mergePlugin(element2, existing, sourceDominant, context);
                        master.put(key2, element2);
                        if (pending.isEmpty()) {
                            continue;
                        }
                        predecessors.put(key2, pending);
                        pending = new ArrayList<Plugin>();
                    }
                    else {
                        pending.add(element2);
                    }
                }
                final List<Plugin> result = new ArrayList<Plugin>(src.size() + tgt.size());
                for (final Map.Entry<Object, Plugin> entry : master.entrySet()) {
                    final List<Plugin> pre = predecessors.get(entry.getKey());
                    if (pre != null) {
                        result.addAll(pre);
                    }
                    result.add(entry.getValue());
                }
                result.addAll(pending);
                target.setPlugins(result);
            }
        }
        
        @Override
        protected void mergePlugin(final Plugin target, final Plugin source, final boolean sourceDominant, final Map<Object, Object> context) {
            if (source.isInherited()) {
                this.mergeConfigurationContainer(target, source, sourceDominant, context);
            }
            this.mergePlugin_GroupId(target, source, sourceDominant, context);
            this.mergePlugin_ArtifactId(target, source, sourceDominant, context);
            this.mergePlugin_Version(target, source, sourceDominant, context);
            this.mergePlugin_Extensions(target, source, sourceDominant, context);
            this.mergePlugin_Dependencies(target, source, sourceDominant, context);
            this.mergePlugin_Executions(target, source, sourceDominant, context);
        }
        
        @Override
        protected void mergeReporting_Plugins(final Reporting target, final Reporting source, final boolean sourceDominant, final Map<Object, Object> context) {
            final List<ReportPlugin> src = source.getPlugins();
            if (!src.isEmpty()) {
                final List<ReportPlugin> tgt = target.getPlugins();
                final Map<Object, ReportPlugin> merged = new LinkedHashMap<Object, ReportPlugin>((src.size() + tgt.size()) * 2);
                for (final ReportPlugin element : src) {
                    final Object key = this.getReportPluginKey(element);
                    if (element.isInherited()) {
                        final ReportPlugin plugin = new ReportPlugin();
                        plugin.setLocation("", element.getLocation(""));
                        plugin.setGroupId(null);
                        this.mergeReportPlugin(plugin, element, sourceDominant, context);
                        merged.put(key, plugin);
                    }
                }
                for (final ReportPlugin element : tgt) {
                    final Object key = this.getReportPluginKey(element);
                    final ReportPlugin existing = merged.get(key);
                    if (existing != null) {
                        this.mergeReportPlugin(element, existing, sourceDominant, context);
                    }
                    merged.put(key, element);
                }
                target.setPlugins((List)new ArrayList(merged.values()));
            }
        }
    }
}
