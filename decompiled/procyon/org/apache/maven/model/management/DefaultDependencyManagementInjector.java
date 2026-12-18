// 
// Decompiled by Procyon v0.6.0
// 

package org.apache.maven.model.management;

import java.util.List;
import org.apache.maven.model.Exclusion;
import java.util.Iterator;
import java.util.Map;
import org.apache.maven.model.DependencyManagement;
import java.util.Collections;
import org.apache.maven.model.Dependency;
import java.util.HashMap;
import org.apache.maven.model.merge.MavenModelMerger;
import org.apache.maven.model.building.ModelProblemCollector;
import org.apache.maven.model.building.ModelBuildingRequest;
import org.apache.maven.model.Model;
import javax.inject.Singleton;
import javax.inject.Named;

@Named
@Singleton
public class DefaultDependencyManagementInjector implements DependencyManagementInjector
{
    private ManagementModelMerger merger;
    
    public DefaultDependencyManagementInjector() {
        this.merger = new ManagementModelMerger();
    }
    
    @Override
    public void injectManagement(final Model model, final ModelBuildingRequest request, final ModelProblemCollector problems) {
        this.merger.mergeManagedDependencies(model);
    }
    
    protected static class ManagementModelMerger extends MavenModelMerger
    {
        public void mergeManagedDependencies(final Model model) {
            final DependencyManagement dependencyManagement = model.getDependencyManagement();
            if (dependencyManagement != null) {
                final Map<Object, Dependency> dependencies = new HashMap<Object, Dependency>();
                final Map<Object, Object> context = Collections.emptyMap();
                for (final Dependency dependency : model.getDependencies()) {
                    final Object key = this.getDependencyKey(dependency);
                    dependencies.put(key, dependency);
                }
                for (final Dependency managedDependency : dependencyManagement.getDependencies()) {
                    final Object key = this.getDependencyKey(managedDependency);
                    final Dependency dependency2 = dependencies.get(key);
                    if (dependency2 != null) {
                        this.mergeDependency(dependency2, managedDependency, false, context);
                    }
                }
            }
        }
        
        @Override
        protected void mergeDependency_Optional(final Dependency target, final Dependency source, final boolean sourceDominant, final Map<Object, Object> context) {
        }
        
        @Override
        protected void mergeDependency_Exclusions(final Dependency target, final Dependency source, final boolean sourceDominant, final Map<Object, Object> context) {
            final List<Exclusion> tgt = target.getExclusions();
            if (tgt.isEmpty()) {
                final List<Exclusion> src = source.getExclusions();
                for (final Exclusion element : src) {
                    final Exclusion clone = element.clone();
                    target.addExclusion(clone);
                }
            }
        }
    }
}
