// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.profile;

import org.apache.maven.model.ReportSet;
import org.apache.maven.model.ReportPlugin;
import org.apache.maven.model.Reporting;
import org.apache.maven.model.PluginExecution;
import java.util.Iterator;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;
import org.apache.maven.model.Plugin;
import java.util.LinkedHashMap;
import java.util.Map;
import org.apache.maven.model.PluginContainer;
import java.util.Collections;
import org.apache.maven.model.merge.MavenModelMerger;
import org.apache.maven.model.BuildBase;
import org.apache.maven.model.Build;
import org.apache.maven.model.ModelBase;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Profile;
import org.apache.maven.model.Model;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultProfileInjector implements ProfileInjector
{
    private ProfileModelMerger merger;
    
    public DefaultProfileInjector() {
        this.merger = new ProfileModelMerger();
    }
    
    @Override
    public void injectProfile(final Model model, final Profile profile, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        if (profile != null) {
            this.merger.mergeModelBase(model, profile);
            if (profile.getBuild() != null) {
                if (model.getBuild() == null) {
                    model.setBuild(new Build());
                }
                this.merger.mergeBuildBase(model.getBuild(), profile.getBuild());
            }
        }
    }
    
    protected static class ProfileModelMerger extends MavenModelMerger
    {
        public void mergeModelBase(final ModelBase target, final ModelBase source) {
            this.mergeModelBase(target, source, true, Collections.emptyMap());
        }
        
        public void mergeBuildBase(final BuildBase target, final BuildBase source) {
            this.mergeBuildBase(target, source, true, Collections.emptyMap());
        }
        
        @Override
        protected void mergePluginContainer_Plugins(final PluginContainer target, final PluginContainer source, final boolean sourceDominant, final Map<Object, Object> context) {
            final List<Plugin> src = source.getPlugins();
            if (!src.isEmpty()) {
                final List<Plugin> tgt = target.getPlugins();
                final Map<Object, Plugin> master = new LinkedHashMap<Object, Plugin>(tgt.size() * 2);
                for (final Plugin element : tgt) {
                    final Object key = this.getPluginKey(element);
                    master.put(key, element);
                }
                final Map<Object, List<Plugin>> predecessors = new LinkedHashMap<Object, List<Plugin>>();
                List<Plugin> pending = new ArrayList<Plugin>();
                for (final Plugin element2 : src) {
                    final Object key2 = this.getPluginKey(element2);
                    final Plugin existing = master.get(key2);
                    if (existing != null) {
                        this.mergePlugin(existing, element2, sourceDominant, context);
                        if (pending.isEmpty()) {
                            continue;
                        }
                        predecessors.put(key2, pending);
                        pending = new ArrayList<Plugin>();
                    }
                    else {
                        pending.add(element2.clone());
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
        protected void mergePlugin_Executions(final Plugin target, final Plugin source, final boolean sourceDominant, final Map<Object, Object> context) {
            final List<PluginExecution> src = source.getExecutions();
            if (!src.isEmpty()) {
                final List<PluginExecution> tgt = target.getExecutions();
                final Map<Object, PluginExecution> merged = new LinkedHashMap<Object, PluginExecution>((src.size() + tgt.size()) * 2);
                for (final PluginExecution element : tgt) {
                    final Object key = this.getPluginExecutionKey(element);
                    merged.put(key, element);
                }
                for (final PluginExecution element : src) {
                    final Object key = this.getPluginExecutionKey(element);
                    final PluginExecution existing = merged.get(key);
                    if (existing != null) {
                        this.mergePluginExecution(existing, element, sourceDominant, context);
                    }
                    else {
                        merged.put(key, element.clone());
                    }
                }
                target.setExecutions(new ArrayList<PluginExecution>(merged.values()));
            }
        }
        
        @Override
        protected void mergeReporting_Plugins(final Reporting target, final Reporting source, final boolean sourceDominant, final Map<Object, Object> context) {
            final List<ReportPlugin> src = source.getPlugins();
            if (!src.isEmpty()) {
                final List<ReportPlugin> tgt = target.getPlugins();
                final Map<Object, ReportPlugin> merged = new LinkedHashMap<Object, ReportPlugin>((src.size() + tgt.size()) * 2);
                for (final ReportPlugin element : tgt) {
                    final Object key = this.getReportPluginKey(element);
                    merged.put(key, element);
                }
                for (final ReportPlugin element : src) {
                    final Object key = this.getReportPluginKey(element);
                    final ReportPlugin existing = merged.get(key);
                    if (existing == null) {
                        merged.put(key, element.clone());
                    }
                    else {
                        this.mergeReportPlugin(existing, element, sourceDominant, context);
                    }
                }
                target.setPlugins((List)new ArrayList(merged.values()));
            }
        }
        
        @Override
        protected void mergeReportPlugin_ReportSets(final ReportPlugin target, final ReportPlugin source, final boolean sourceDominant, final Map<Object, Object> context) {
            final List<ReportSet> src = source.getReportSets();
            if (!src.isEmpty()) {
                final List<ReportSet> tgt = target.getReportSets();
                final Map<Object, ReportSet> merged = new LinkedHashMap<Object, ReportSet>((src.size() + tgt.size()) * 2);
                for (final ReportSet element : tgt) {
                    final Object key = this.getReportSetKey(element);
                    merged.put(key, element);
                }
                for (final ReportSet element : src) {
                    final Object key = this.getReportSetKey(element);
                    final ReportSet existing = merged.get(key);
                    if (existing != null) {
                        this.mergeReportSet(existing, element, sourceDominant, context);
                    }
                    else {
                        merged.put(key, element.clone());
                    }
                }
                target.setReportSets(new ArrayList<ReportSet>(merged.values()));
            }
        }
    }
}
